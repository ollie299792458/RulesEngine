package com.ollieapps.rulesengine.rulesengine.database;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.ReConfig;
import com.ollieapps.rulesengine.rulesengine.ReEvent;
import com.ollieapps.rulesengine.rulesengine.constants.Constants;
import com.ollieapps.rulesengine.rulesengine.constants.Status;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;
import com.ollieapps.rulesengine.rulesengine.internal.Action;
import com.ollieapps.rulesengine.rulesengine.internal.State;
import com.ollieapps.rulesengine.rulesengine.internal.StateMachine;
import com.ollieapps.rulesengine.rulesengine.libraries.RuleDecoder;
import com.ollieapps.rulesengine.rulesengine.libraries.Validator;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @author Oliver Black
 *
 * Main class of Rules Engine backend, performs almost all database transactions, most of its
 * methods have a one to on relationsip with {@link ReConfig} or {@link ReEvent}
 */
public class DataSource {

    private SQLiteDatabase db;
    private Context context;

    /**
     * closes the database to future reads, releases it
     */
    public void close(){
        db.close();
        Log.v(Constants.DB_TAG,"Database closed");
    }

    /**
     * opens that database, allowing reads
     * @param context context with which to open database
     */
    public void open(Context context){
        this.context = context;
        reSQLh dbHelper = new reSQLh(context);
        Log.v(Constants.DB_TAG,"Database opened");
        db = dbHelper.getWritableDatabase();
    }

    /**
     * Adds a state machine to the Rules Engine, database must be open
     * @param stateMachineName name of state machine
     * @param stateMachineHandle handle to be mutated to be attached to state machine
     * @return {@link Status} representing result
     */
    public Status insertStateMachine(String stateMachineName, StateMachineHandle stateMachineHandle) {
        //remove whitespace and lowercase the name
        stateMachineName=stateMachineName.trim().toLowerCase();
        //see if database already contains a state machine with name provided
        Cursor check = db.query(reSQLh.TABLE_STATE_MACHINES,
                new String[]{reSQLh.COLUMN_STATE_MACHINE_NAME},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" + stateMachineName+"'",
                null, null, null, null);

        if (check.getCount() > 0) {
            check.close();
            //if it does, log the error
            Log.e(Constants.RE_TAG,"Failed to add state machine: State machine name not unique: '"+stateMachineName+"'");
            return Status.RE_STATUS_NAME_NOT_UNIQUE;
        } else {
            check.close();
            //create a new state machine to mutate handle with
            StateMachine stateMachine = new StateMachine(stateMachineName,0,0);
            stateMachineHandle.setStateMachine(stateMachine);

            //insert new state machine into database
            ContentValues values = new ContentValues();
            values.put(reSQLh.COLUMN_STATE_MACHINE_NAME,stateMachine.getName());

            db.insert(reSQLh.TABLE_STATE_MACHINES, null, values);
            //log success
            Log.i(Constants.RE_TAG,"State machine added with name: '"+stateMachineName+"'");
            return Status.RE_STATUS_OK;
        }
    }

    /**
     * Inserts a state into the database, database must be open
     * @param stateName name of state to be added
     * @param stateMachineHandle state machine to be added to
     * @param stateHandle handle to be mutated
     * @param context context of calling application
     * @return {@link Status} representing result
     */
    public Status insertState(String stateName, StateMachineHandle stateMachineHandle, StateHandle stateHandle, Context context) {
        //remove whitespace and lower case name
        stateName=stateName.trim().toLowerCase();
        if (!Validator.validStateMachineHandle(stateMachineHandle, context)){
            //if state machine handle isn't valid, log error
            Log.e(Constants.RE_TAG,"Failed to add state: Bad state machine handle when trying to add: '"+stateName+"'");
            return Status.RE_STATUS_BAD_MACHINE_HANDLE;
        } else {
            //if it is, check the database for an instance with the same state machine name as the
            //handle provided, and the same state name as provided
            Cursor check = db.query(reSQLh.TABLE_STATES,
                    new String[]{reSQLh.COLUMN_STATE_NAME},
                    reSQLh.COLUMN_STATE_NAME + " = '" + stateName +"'"
                            + " AND " + reSQLh.COLUMN_STATE_MACHINE_NAME
                            + " = '" + stateMachineHandle.getStateMachine().getName()+"'",
                    null, null, null, null);
            if (check.getCount() > 0) {
                check.close();
                //if it exists, log the error
                Log.e(Constants.RE_TAG,"Failed to add state: State name not unique: '"+stateName+"', in state machine: '"+stateMachineHandle.save()+"'");
                return Status.RE_STATUS_NAME_NOT_UNIQUE;
            } else {
                check.close();
                //if it doesn't
                ContentValues values = new ContentValues();
                //create a new state object with state machine and state name specified
                State state = new State(0,stateName, stateMachineHandle.getStateMachine().getName());
                //put it in the database
                values.put(reSQLh.COLUMN_STATE_NAME, state.getName());
                values.put(reSQLh.COLUMN_STATE_MACHINE_NAME, state.getStateMachineName());
                //record its Id
                long insertId = db.insert(reSQLh.TABLE_STATES, null, values);
                //add the Id to the state object and mutate the handle
                state.setId(insertId);
                stateHandle.setState(state);
                //log the success
                Log.i(Constants.RE_TAG,"State added with name: '"+stateName+"', to state machine: '"+stateMachineHandle.save()+"'");
                return Status.RE_STATUS_OK;
            }
        }
    }

    /**
     * Sets the current state of a state machine, almost identical to
     * {@link #setInitialState(StateHandle, StateMachineHandle)},
     * so see this method for in depth comments
     * @param stateHandle state to be set as current
     * @param stateMachineHandle state machine for it to be set it
     * @return {@link Status} representing result
     */
    public Status setCurrentState(StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        //see setInitialState for explanation
        if (!Validator.validStateMachineHandle(stateMachineHandle, context)){
            Log.e(Constants.RE_TAG,"Failed to set current state: Bad state machine handle");
            return Status.RE_STATUS_BAD_MACHINE_HANDLE;
        } else {
            if (!Validator.validStateHandle(stateMachineHandle, stateHandle,context)) {
                Log.e(Constants.RE_TAG,"Failed to set current state: Bad state handle");
                return Status.RE_STATUS_BAD_STATE_HANDLE;
            } else {
                Cursor check = db.query(reSQLh.TABLE_STATES,
                        new String[]{reSQLh.COLUMN_STATE_ID},
                        reSQLh.COLUMN_STATE_MACHINE_NAME + " = '"
                                + stateMachineHandle.getStateMachine().getName() + "' AND "
                                + reSQLh.COLUMN_STATE_ID + " = '"
                                + stateHandle.getState().getId()+"'",
                        null, null, null, null);

                if (check.getCount() != 1) {
                    check.close();
                    Log.e(Constants.RE_TAG,"Failed to set current state: Missing state: '"
                            +stateHandle.getState().getName()+"', in state machine: '"
                            +stateMachineHandle.getStateMachine().getName()+"'");
                    return Status.RE_STATUS_MISSING_STATE;
                } else {
                    check.close();
                    ContentValues values = new ContentValues();

                    values.put(reSQLh.COLUMN_CURRENT_STATE, stateHandle.getState().getId());

                    db.update(reSQLh.TABLE_STATE_MACHINES, values,
                            reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" +
                                    stateMachineHandle.getStateMachine().getName()+"'", null);

                    stateMachineHandle.getStateMachine().setCurrentState(stateHandle.getState().getId());

                    Log.i(Constants.RE_TAG,"Current state set as: '"+stateHandle.getState().getName()
                            +"', in state machine: '"+stateMachineHandle.getStateMachine().getName()+"'");
                    return Status.RE_STATUS_OK;
                }
            }
        }
    }

    /**
     * Sets the initial state of the state machine specified to be the state specified
     * @param stateHandle the state to be set as initial
     * @param stateMachineHandle the state machine in which it should be set
     * @return {@link Status} representing result
     */
    public Status setInitialState(StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        if (!Validator.validStateMachineHandle(stateMachineHandle, context)){
            //log if state machine handle is invalid
            Log.e(Constants.RE_TAG, "Failed to set initial state: Bad state machine handle");
            return Status.RE_STATUS_BAD_MACHINE_HANDLE;
        } else {
            if (!Validator.validStateHandle(stateMachineHandle, stateHandle, context)) {
                //log if state handle is invalid
                Log.e(Constants.RE_TAG,"Failed to set initial state: Bad state handle");
                return Status.RE_STATUS_BAD_STATE_HANDLE;
            } else {
                //check the state described exists in the state machine described
                Cursor check = db.query(reSQLh.TABLE_STATES,
                        new String[]{reSQLh.COLUMN_STATE_ID},
                        reSQLh.COLUMN_STATE_MACHINE_NAME + " = '"
                                + stateMachineHandle.getStateMachine().getName() + "' AND "
                                + reSQLh.COLUMN_STATE_ID + " = '"
                                + stateHandle.getState().getId()+"'",
                        null, null, null, null);

                if (check.getCount() != 1) {
                    check.close();
                    //if it doesn't, log the failure
                    Log.e(Constants.RE_TAG, "Failed to set initial state: Missing state: '"
                            + stateHandle.getState().getName() + "', in state machine: '"
                            + stateMachineHandle.getStateMachine().getName() + "'");
                    return Status.RE_STATUS_BAD_STATE_HANDLE;
                } else {
                    check.close();
                    ContentValues values = new ContentValues();
                    //if it does, set the initial state in the database to the one specified
                    values.put(reSQLh.COLUMN_INITIAL_STATE, stateHandle.getState().getId());

                    db.update(reSQLh.TABLE_STATE_MACHINES, values,
                            reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" +
                                    stateMachineHandle.getStateMachine().getName()+"'", null);
                    //update the state machine handle
                    stateMachineHandle.getStateMachine().setInitialState(stateHandle.getState().getId());
                    //log the success
                    Log.i(Constants.RE_TAG,"Initial state set as: '"+stateHandle.getState().getName()
                            +"', in state machine: '"+stateMachineHandle.getStateMachine().getName()+"'");
                    return Status.RE_STATUS_OK;
                }
            }
        }
    }

    /**
     * Inserts a rule into the state in the state machine specified
     * @param eventName the event to trigger the actions
     * @param actionStatement the actions to be triggered
     * @param stateHandle the state to be added to
     * @param stateMachineHandle the state machine to be added to
     * @return {@link Status} representing result
     */
    public Status insertRule(String eventName, String actionStatement, StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        //remove whitespace and lower case the event
        eventName=eventName.trim().toLowerCase();
        if (!Validator.validStateMachineHandle(stateMachineHandle, context)){
            //check state machine handle and log failure
            Log.e(Constants.RE_TAG,"Failed to add rule: Bad state machine handle");
            return Status.RE_STATUS_BAD_MACHINE_HANDLE;
        } else {
            if (!Validator.validStateHandle(stateMachineHandle, stateHandle, context)) {
                //check state handle and log failure
                Log.e(Constants.RE_TAG,"Failed to add rule: Bad state handle");
                return Status.RE_STATUS_BAD_STATE_HANDLE;
            } else {
                if (eventName.matches("\\s")){
                    //check if the event name contains any white space characters, logging failure
                    Log.e(Constants.RE_TAG,"Failed to add rule: Event name contains whitespace");
                    return Status.RE_STATUS_BAD_EVENT;
                } else {
                    //check if the event with the name given, in the state given, in the state
                    //machine given already exists
                    String checkQuery = "SELECT "
                            + reSQLh.COLUMN_EVENT_NAME + " FROM "
                            + reSQLh.TABLE_RULES + " INNER JOIN "
                            + reSQLh.TABLE_STATES + " ON ( "
                            + reSQLh.TABLE_RULES + "."
                            + reSQLh.COLUMN_STATE_ID + " AND "
                            + reSQLh.TABLE_STATES + "."
                            + reSQLh.COLUMN_STATE_ID + " ) WHERE ("
                            + reSQLh.TABLE_STATES + "."
                            + reSQLh.COLUMN_STATE_MACHINE_NAME + " = "
                            + "'" + stateMachineHandle.getStateMachine().getName() + "' AND "
                            + reSQLh.TABLE_RULES + "."
                            + reSQLh.COLUMN_STATE_ID + " = "
                            + "'" + stateHandle.getState().getId() + "' AND "
                            + reSQLh.TABLE_RULES + "."
                            + reSQLh.COLUMN_EVENT_NAME + " = '"
                            + eventName + "')";
                    Cursor check = db.rawQuery(checkQuery, null);
                    if (check.getCount() != 0) {
                        check.close();
                        //if it does, log the failure
                        Log.e(Constants.RE_TAG, "Failed to add rule: Repeated event in state :'" + stateHandle.getState().getName()
                                + "', in state machine: '" + stateMachineHandle.getStateMachine().getName() + "'");
                        return Status.RE_STATUS_REPEATED_EVENT;
                    } else {
                        check.close();
                        //if it doesn't decode the action statement
                        RuleDecoder decoder = new RuleDecoder(context);
                        decoder.decode(actionStatement);
                        if (decoder.isValid) {
                            //if the action statement is valid, get the list of actions
                            ArrayList<Action> actions = decoder.getActions();
                            ContentValues values = new ContentValues();
                            //add the event name to the database
                            values.put(reSQLh.COLUMN_STATE_ID, stateHandle.getState().getId());
                            values.put(reSQLh.COLUMN_EVENT_NAME, eventName);
                            //recording the id
                            long ruleId = db.insert(reSQLh.TABLE_RULES, null,
                                    values);
                            //add the action(s) to the database, associating them with the event by
                            //using the id above
                            for (int i = 0; i < actions.size(); i++) {
                                values = new ContentValues();
                                values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME,
                                        actions.get(i).getType());
                                values.put(reSQLh.COLUMN_VALUE,
                                        actions.get(i).getValue());
                                values.put(reSQLh.COLUMN_SOURCE_NAME,
                                        actions.get(i).getSourceName());
                                values.put(reSQLh.COLUMN_RULE_ID,
                                        ruleId);
                                db.insert(reSQLh.TABLE_ACTIONS, null, values);
                            }

                            //log the success
                            Log.i(Constants.RE_TAG, "Rule added with event: '" + eventName
                                    + "', in state: '" + stateHandle.getState().getName()
                                    + "', in state machine: '" + stateMachineHandle.getStateMachine().getName()
                                    + "', with action statement: '" + actionStatement + "'");
                            return Status.RE_STATUS_OK;
                        } else {
                            //log the failure if the action statement is invalid
                            Log.e(Constants.RE_TAG, "Failed to add rule: Invalid action statement, with event: '" + eventName
                                    + "', in state: '" + stateHandle.getState().getName()
                                    + "', in state machine: '" + stateMachineHandle.getStateMachine().getName()
                                    + "', with (invalid) action statement: '" + actionStatement + "'");
                            return Status.RE_STATUS_BAD_ACTION;
                        }
                    }
                }
            }
        }
    }

    /**
     * Initialises the database, deleting and recreating all the tables
     * @return {@link Status} representing result
     */
    public Status initialise() {
        //delete action handler table, and log it
        Log.v(Constants.DB_TAG,"Action handler table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_ACTIONHANDLERS);
        //recreate action handler table
        db.execSQL(reSQLh.TABLE_ACTIONHANDLERS_CREATE);
        //delete and recreate other tables using reInitialise
        Status result = reInitialise();

        //add all the built in action handlers to the action handler table
        ContentValues values = new ContentValues();

        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME, Constants.ALERT);

        db.insert(reSQLh.TABLE_ACTIONHANDLERS,null,values);

        values = new ContentValues();

        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME, Constants.TIMEOUT);

        db.insert(reSQLh.TABLE_ACTIONHANDLERS,null,values);

        values = new ContentValues();

        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME, Constants.EVENT);

        db.insert(reSQLh.TABLE_ACTIONHANDLERS,null,values);

        values = new ContentValues();

        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME, Constants.GOTO);

        db.insert(reSQLh.TABLE_ACTIONHANDLERS,null,values);
        return result;
    }

    /**
     * Reinitialises the database, by deleting and recreating all the tables
     * except for the action handlers
     * @return {@link Status} representing result
     */
    public Status reInitialise() {
        //delete the state machine table, and log the resetting
        Log.v(Constants.DB_TAG,"State machine table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_STATE_MACHINES);
        //recreate the state machine table
        db.execSQL(reSQLh.TABLE_STATE_MACHINES_CREATE);

        //as above for the other tables
        Log.v(Constants.DB_TAG,"State table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_STATES);
        db.execSQL(reSQLh.TABLE_STATES_CREATE);

        Log.v(Constants.DB_TAG,"Events table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_RULES);
        db.execSQL(reSQLh.TABLE_RULES_CREATE);

        Log.v(Constants.DB_TAG,"Actions table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_ACTIONS);
        db.execSQL(reSQLh.TABLE_ACTIONS_CREATE);

        return Status.RE_STATUS_OK;
    }

    /**
     * Adds a custom action handler to the action handler table
     * @param actionName the action handler to be added
     * @return {@link Status} representing result
     */
    public Status registerActionHandler(String actionName) {
        ContentValues values = new ContentValues();
        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME,actionName);
        try {
            //as action handler is the primary key, no need to check, just try to insert
            //new action handler into database
            db.insert(reSQLh.TABLE_ACTIONHANDLERS, null, values);
            //log success
            Log.i(Constants.RE_TAG, "Action handler registered with name: '"+actionName+"'");
            return Status.RE_STATUS_OK;
        } catch (SQLiteException e){
            //if the insertion fails (implying duplicate), log failure
            Log.e(Constants.RE_TAG, "Action handler already exists: '"+actionName+"'");
            return Status.RE_STATUS_NAME_NOT_UNIQUE;
        }
    }

    /**
     * Method called both internally (by {@link #reTimeout(String, String, String, String, android.content.Context)}
     * and {@link #reGoTo(String, String, String, android.content.Context)} and externally by
     * {@link ReEvent#reRaiseEvent(String, String, android.content.Context)}. Gets a list of all events
     * matching the event name from the database, and handles them all sequentially
     * in the order added (in the order of their Ids).
     * @param eventName event raised
     * @param eventSource source of the event raised
     * @param stateMachineName state machine in which event raised (internal calls only)
     * @param stateName state in which event raised (timeouts only)
     * @return {@link Status} representing result
     */
    public Status raiseEvent(String eventName, String eventSource, String stateMachineName, String stateName) {
        //isn't called by ReConfig, so need to check state of Rules Engine
        SharedPreferences sp = context.getSharedPreferences(Constants.SHARED_PREFERENCES_KEY,Context.MODE_PRIVATE);
        boolean running = sp.getBoolean(Constants.RUNNING,false);
        if (running) {
            //if running, log that event has been raised
            Log.i(Constants.RE_TAG, "Event: '" + eventName + "', with source: '" + eventSource + "', triggered");
            //get all actions (and other relevant info: state and state machines), that are
            //triggered by the event. That is to say, when their event name is equal to the event
            //called, and that their state id is equal to their state machine current state
            //(meaning they are in the current state)
            String rawQuery = "SELECT "
                    + reSQLh.TABLE_STATE_MACHINES + "."
                    + reSQLh.COLUMN_STATE_MACHINE_NAME + ", "

                    + reSQLh.TABLE_STATES + "."
                    + reSQLh.COLUMN_STATE_NAME + ", "

                    + reSQLh.TABLE_ACTIONS + "."
                    + reSQLh.COLUMN_ACTIONHANDLER_NAME + ", "

                    + reSQLh.TABLE_ACTIONS + "."
                    + reSQLh.COLUMN_VALUE + ", "

                    + reSQLh.TABLE_ACTIONS + "."
                    + reSQLh.COLUMN_SOURCE_NAME + " "

                    + "FROM "
                    + reSQLh.TABLE_ACTIONS + " "
                    //join all other relevant tables on (i.e. all of them)
                    + "INNER JOIN "
                    + reSQLh.TABLE_RULES + " "
                    + "ON ("
                    + reSQLh.TABLE_ACTIONS + "." + reSQLh.COLUMN_RULE_ID + " "
                    + "= "
                    + reSQLh.TABLE_RULES + "." + reSQLh.COLUMN_RULE_ID + ") "

                    + "INNER JOIN "
                    + reSQLh.TABLE_ACTIONHANDLERS + " "
                    + "ON ("
                    + reSQLh.TABLE_ACTIONS + "." + reSQLh.COLUMN_ACTIONHANDLER_NAME + " "
                    + "= "
                    + reSQLh.TABLE_ACTIONHANDLERS + "." + reSQLh.COLUMN_ACTIONHANDLER_NAME + ") "

                    + "INNER JOIN "
                    + reSQLh.TABLE_STATES + " "
                    + "ON ("
                    + reSQLh.TABLE_STATES + "." + reSQLh.COLUMN_STATE_ID + " "
                    + "= "
                    + reSQLh.TABLE_RULES + "." + reSQLh.COLUMN_STATE_ID + ") "

                    + "INNER JOIN "
                    + reSQLh.TABLE_STATE_MACHINES + " "
                    + "ON ("
                    + reSQLh.TABLE_STATES + "." + reSQLh.COLUMN_STATE_MACHINE_NAME + " "
                    + "= "
                    + reSQLh.TABLE_STATE_MACHINES + "." + reSQLh.COLUMN_STATE_MACHINE_NAME + ") "
                    //get only the entries triggered by this event
                    + "WHERE ("
                    + reSQLh.TABLE_RULES + "." + reSQLh.COLUMN_EVENT_NAME + " "
                    + "= "
                    + "'" + eventName.trim().toLowerCase() + "') "
                    + "AND ("
                    //and that are attached to a current state
                    + reSQLh.TABLE_STATE_MACHINES + "."
                    + reSQLh.COLUMN_CURRENT_STATE + " "
                    + "= "
                    + reSQLh.TABLE_STATES + "."
                    + reSQLh.COLUMN_STATE_ID + ") ";
            if (stateMachineName != null) {
                if (!stateMachineName.isEmpty()) {
                    //if a state machine name is supplied, get only entries from that state machine
                    rawQuery = rawQuery + " AND ("
                            + reSQLh.TABLE_STATE_MACHINES + "."
                            + reSQLh.COLUMN_STATE_MACHINE_NAME
                            + " = '"
                            + stateMachineName.trim() + "')";
                }
            }
            if (stateName != null) {
                if (!stateName.isEmpty()) {
                    //if a state name is supplied, get only entries from that state
                    //this handles other events happening before timeouts expire that change the
                    //state, which would result in the timeout event being called on the
                    //wrong state
                    rawQuery = rawQuery + " AND ("
                            + reSQLh.TABLE_STATES + "."
                            + reSQLh.COLUMN_STATE_NAME
                            + " = '"
                            + stateName.trim() + "')";
                }
            }

            Cursor result = db.rawQuery(rawQuery, null);
            result.moveToFirst();
            Status status = Status.RE_STATUS_OK;
            while (!result.isAfterLast()&&(status==Status.RE_STATUS_OK)) {
                //while there are no errors, step through all the entries retrieved from the
                //database, handling the actions
                status = handleAction(result.getString(result.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME)),
                        result.getString(result.getColumnIndex(reSQLh.COLUMN_STATE_NAME)),
                        result.getString(result.getColumnIndex(reSQLh.COLUMN_ACTIONHANDLER_NAME)),
                        result.getString(result.getColumnIndex(reSQLh.COLUMN_VALUE)),
                        result.getString(result.getColumnIndex(reSQLh.COLUMN_SOURCE_NAME)),
                        eventSource,
                        context);

                result.moveToNext();
            }
            if (status==Status.RE_STATUS_OK) {
                //if all actions were handled correctly, log success
                //if they weren't, the error status is returned, and the failure logged at the
                //location of the error
                Log.d(Constants.RE_TAG, "Event: '" + eventName
                        + "', with source: '"
                        + eventSource + "', handled (" + result.getCount() + " actions handled)");
            }
            result.close();
            return status;
        } else {
            //if the rules engine isn't running, log failure
            Log.e(Constants.RE_TAG, "Rules Engine isn't running, attempted call: " +
                    "Event '"+eventName+"', with source: '"+eventSource+"'");
            return Status.RE_STATUS_NOT_RUNNING;
        }
    }

    /**
     * Handles individual actions passed to it by {@link #raiseEvent(String, String, String, String)}
     * @param stateMachineName name of state machine
     * @param stateName name of state
     * @param actionHandler type of action
     * @param value parameter for action
     * @param actionSource source of action (if event)
     * @param eventSource source of action (all others)
     * @param context context of calling application
     * @return {@link Status} representing result
     */
    private Status handleAction(String stateMachineName, String stateName , String actionHandler,
                                String value, String actionSource, String eventSource, Context context) {
        //log action being triggered
        Log.v(Constants.RE_TAG,"Action: '"+ actionHandler
                +"', with parameter: '"+value+"', and source:" +
                " '"+eventSource+"', triggered");
        //if a source is supplied by the action, use it, else use the source from the event
        if (actionSource==null){
            actionSource=eventSource;
        } else if (actionSource.isEmpty()){
            actionSource=eventSource;
        }

        //handle the action by action handler
        switch (actionHandler) {
            case Constants.ALERT: {
                //raise alerts in reEvent
                ReEvent reEvent = new ReEvent(context);
                return reEvent.reRaiseAlert(value, eventSource);
            }
            case Constants.GOTO:
                //use method for gotos
                return reGoTo(stateMachineName, value,eventSource, context);
            case Constants.TIMEOUT:
                //use method for timeouts
                return reTimeout(value,stateMachineName,stateName, eventSource,context);
            case Constants.EVENT: {
                //use main reEvent method for events
                ReEvent reEvent = new ReEvent(context);
                return reEvent.reRaiseEvent(value, actionSource, context);
            }
            default: {
                //use reEvent method for custom actions
                ReEvent reEvent = new ReEvent(context);
                return reEvent.reRaiseCustomAction(actionHandler, value);
            }
        }
    }

    /**
     * Handles timeouts by scheduling a TIMEOUT in the number of seconds specified. When the
     * event is called, both a state machine name (so the event is local to the state machine)
     * and a state name are passed. The state name is passed so that if the state machine has moved
     * on (another event has changed the state), then the TIMEOUT event will have no effect (as
     * the database query comes up blank, as the current state isn't the state supplied).
     * The effect of this is that when the state machine transitions states, all timeouts are
     * cancelled.
     * <p>
     * Please note that the event status cannot be passed back up through a timeout (It can't time
     * travel), so some status's are lost, but the log remains complete.
     *
     * @param value the time to timeout for in seconds
     * @param stateMachineName the state machine to call the timeout on
     * @param stateName the state to call the timeout on
     * @param source the source of the timeout
     * @param context the context of the calling application
     * @return {@link Status} representing result
     */
    private Status reTimeout(String value, final String stateMachineName, final String stateName, final String source, final Context context) {
        Timer timer = new Timer();
        //validate value, may be unnecessary.
        if (value.matches("^\\d+$")) {
            //schedule a timeout event for the time supplied times 1000 milliseconds.
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    open(context);
                    raiseEvent(Constants.TIMEOUT, source, stateMachineName, stateName);
                    close();
                }
            }, Integer.parseInt(value) * 1000);
            //log success
            Log.i(Constants.RE_TAG, "TIMEOUT scheduled in: " + value + " seconds, in state machine: '"
                + stateMachineName +"', with source: '"+source+"'");
            return Status.RE_STATUS_OK;
        } else {
            //log failure
            Log.e(Constants.RE_TAG, "TIMEOUT not scheduled, invalid time: "+value);
            return Status.RE_STATUS_UNEXPECTED_PARAMETERS;
        }
    }

    /**
     * Method for handling goto's, changes the current state of the state machine, and raises an
     * enter event local to that state machine.
     *
     * @param stateMachineName state machine on which to perform goto,
     *                         and on which to raise enter event
     * @param value the state to goto
     * @param source the source of the goto, and the enter event
     * @param context the context of the calling application
     * @return {@link Status} representing result
     */
    private Status reGoTo(String stateMachineName, String value, String source, Context context) {
        ContentValues values = new ContentValues();
        //check the value of the state to goto exists in the state machine specified
        Cursor result = db.query(reSQLh.TABLE_STATES,new String[] {reSQLh.COLUMN_STATE_ID},
                reSQLh.COLUMN_STATE_MACHINE_NAME+" = '"+stateMachineName+"' AND "
                + reSQLh.COLUMN_STATE_NAME+" = '"+value.trim().toLowerCase()+"'",null,null,null,null);

        if (result.getCount()==1) {
            result.moveToFirst();
            //if it does, get the Id of the target state (the value gives the name)
            values.put(reSQLh.COLUMN_CURRENT_STATE, result.getLong(result.getColumnIndex(reSQLh.COLUMN_STATE_ID)));
            //update the current state of the state machine with the new id
            db.update(reSQLh.TABLE_STATE_MACHINES, values,
                    reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" + stateMachineName + "'", null);
            //log success
            Log.i(Constants.RE_TAG, "GOTO handled, current state now: '"+value+"', in state machine: '"+stateMachineName+"'");
            //raise enter event
            Status status = raiseEvent(Constants.ENTER, source, stateMachineName, null);
            result.close();
            return status;
        } else {
            //log failure, missing state
            Log.e(Constants.RE_TAG, "GOTO not handled, target state: '"+value+"', not found in state machine: '"+stateMachineName+"'");
            result.close();
            return Status.RE_STATUS_MISSING_STATE;
        }

    }

    /**
     * 'Deinitialises', deletes all tables
     * @return {@link Status} representing result
     */
    public Status shutdown() {
        //deletes all tables and logs it
        Log.v(Constants.DB_TAG,"State machine table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_STATE_MACHINES);

        Log.v(Constants.DB_TAG,"State table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_STATES);

        Log.v(Constants.DB_TAG,"Events table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_RULES);

        Log.v(Constants.DB_TAG,"Actions table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_ACTIONS);

        Log.v(Constants.DB_TAG,"Action handler table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_ACTIONHANDLERS);
        return Status.RE_STATUS_OK;
    }

    /**
     * Called by {@link ReConfig#reStart(android.content.Context)}, finds all the state machines
     * without a current state, and sets their initial state to be their current state.
     * @return {@link Status} representing result
     */
    public Status setCurrentStates() {
        //select all state machines with empty current states
        String rawQuery= "SELECT "
                + reSQLh.COLUMN_INITIAL_STATE+", "
                + reSQLh.COLUMN_CURRENT_STATE+", "
                + reSQLh.COLUMN_STATE_MACHINE_NAME
                + " FROM "
                + reSQLh.TABLE_STATE_MACHINES
                + " WHERE (("
                + reSQLh.COLUMN_CURRENT_STATE
                + " IS NULL ) OR ("
                + reSQLh.COLUMN_CURRENT_STATE
                + " = ''))";
        Cursor result=db.rawQuery(rawQuery,null);
        result.moveToFirst();
        //for all state machines without current state do:
        while (!result.isAfterLast()) {
            //use the initials state id to create a state handle
            StateHandle stateHandle = new StateHandle();
            stateHandle.load(String.valueOf(result.getLong(result.getColumnIndex(reSQLh.COLUMN_INITIAL_STATE))),context);
            //use the state machine name to load a state machine handle
            StateMachineHandle stateMachineHandle = new StateMachineHandle();
            stateMachineHandle.load(result.getString(result.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME)),context);
            //set the current state using the handles
            setCurrentState(stateHandle, stateMachineHandle);
            //log success
            Log.v(Constants.DB_TAG,"Initial state set as current state in: "+result.getString(result.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME)));
            result.moveToNext();
        }
        result.close();
        return Status.RE_STATUS_OK;
    }
}
