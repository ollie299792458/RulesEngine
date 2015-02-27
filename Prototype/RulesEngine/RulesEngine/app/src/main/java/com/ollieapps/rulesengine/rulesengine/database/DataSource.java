package com.ollieapps.rulesengine.rulesengine.database;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.ReConfig;
import com.ollieapps.rulesengine.rulesengine.ReEvent;
import com.ollieapps.rulesengine.rulesengine.enumerations.Status;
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
 * Created by Oliver on 06/11/2014.
 */
public class DataSource {
    //todo put in separate file
    public static final String EVENT = "EVENT";
    public static final String TIMEOUT = "TIMEOUT";
    public static final String GOTO = "GOTO";
    public static final String ALERT = "ALERT";
    public static final String ENTER = "ENTER";
    private SQLiteDatabase db;
    private reSQLh dbHelper;
    private Context context;
    public static final String DB_TAG="ReDatabase";
    public static final String RE_TAG="RulesEngine";


    public DataSource(){
    }

    public void close(){
        db.close();
        Log.v(DB_TAG,"Database closed");
    }

    public void open(Context context){
        this.context = context;
        dbHelper = new reSQLh(context);
        Log.v(DB_TAG,"Database opened");
        db = dbHelper.getWritableDatabase();
    }

    public Status insertStateMachine(String stateMachineName, StateMachineHandle stateMachineHandle) {
        Cursor check = db.query(reSQLh.TABLE_STATE_MACHINES,
                new String[]{reSQLh.COLUMN_STATE_MACHINE_NAME},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" + stateMachineName+"'",
                null, null, null, null);

        if (check.getCount() > 0) {
            check.close();

            Log.e(RE_TAG,"Failed to add state machine: Bad state machine name: '"+stateMachineName+"'");
            return Status.RE_STATUS_BAD_MACHINE_NAME;
        } else {
            check.close();
            StateMachine stateMachine = new StateMachine(stateMachineName,null,null);
            stateMachineHandle.setStateMachine(stateMachine);

            ContentValues values = new ContentValues();
            values.put(reSQLh.COLUMN_STATE_MACHINE_NAME,stateMachine.getName());

            db.insert(reSQLh.TABLE_STATE_MACHINES, null, values);

            Log.i(RE_TAG,"State Machine added with name: '"+stateMachineName+"'");
            return Status.RE_STATUS_OK;
        }
    }

    public Status insertState(String stateName, StateMachineHandle stateMachineHandle, StateHandle stateHandle, Context context) {
        if (!Validator.validStateMachineHandle(stateMachineHandle, context)){
            Log.e(RE_TAG,"Failed to add State: Bad state machine handle when trying to add: '"+stateName+"'");
            return Status.RE_STATUS_BAD_MACHINE_HANDLE;
        } else {
            Cursor check = db.query(reSQLh.TABLE_STATES,
                    new String[]{reSQLh.COLUMN_STATE_NAME},
                    reSQLh.COLUMN_STATE_NAME + " = '" + stateName +"'"
                            + " AND " + reSQLh.COLUMN_STATE_MACHINE_NAME
                            + " = '" + stateMachineHandle.getStateMachine().getName()+"'",
                    null, null, null, null);
            if (check.getCount() > 0) {
                check.close();
                Log.e(RE_TAG,"Failed to add State: Bad state name: '"+stateName+"' in state machine: '"+stateMachineHandle.save()+"'");
                return Status.RE_STATUS_BAD_STATE_NAME;
            } else {
                check.close();
                ContentValues values = new ContentValues();

                State state = new State(0,stateName, stateMachineHandle.getStateMachine().getName());

                values.put(reSQLh.COLUMN_STATE_NAME, state.getName());
                values.put(reSQLh.COLUMN_STATE_MACHINE_NAME, state.getStateMachineName());

                long insertId = db.insert(reSQLh.TABLE_STATES, null, values);

                state.setId(insertId);
                stateHandle.setState(state);

                Log.i(RE_TAG,"State added with name: '"+stateName+"' to state machine: '"+stateMachineHandle.save()+"'");
                return Status.RE_STATUS_OK;
            }
        }
    }

    public Status setCurrentState(StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        if (!Validator.validStateMachineHandle(stateMachineHandle, context)){
            Log.e(RE_TAG,"Failed to set current State: Bad state machine handle");
            return Status.RE_STATUS_BAD_MACHINE_HANDLE;
        } else {
            if (!Validator.validStateHandle(stateMachineHandle, stateHandle,context)) {
                Log.e(RE_TAG,"Failed to set current State: Bad state handle");
                return Status.RE_STATUS_BAD_STATE_HANDLE;
            } else {
                Cursor check = db.query(reSQLh.TABLE_STATES,
                        new String[]{reSQLh.COLUMN_STATE_ID},
                        reSQLh.COLUMN_STATE_MACHINE_NAME + " = '"
                                + stateMachineHandle.getStateMachine().getName() + "' AND "
                                + reSQLh.COLUMN_STATE_ID + " = '"
                                + stateHandle.getState().getName()+"'",
                        null, null, null, null);

                if (check.getCount() != 1) {
                    check.close();
                    Log.e(RE_TAG,"Failed to set current State: Missing state: '"
                            +stateHandle.getState().getName()+"' in state machine: '"
                            +stateMachineHandle.getStateMachine().getName()+"'");
                    return Status.RE_STATUS_MISSING_STATE;
                } else {
                    check.close();
                    ContentValues values = new ContentValues();

                    values.put(reSQLh.COLUMN_STATE_MACHINE_NAME, stateMachineHandle.getStateMachine().getName());
                    values.put(reSQLh.COLUMN_INITIAL_STATE, stateMachineHandle.getStateMachine().getInitialState());
                    values.put(reSQLh.COLUMN_CURRENT_STATE, stateHandle.getState().getId());

                    db.update(reSQLh.TABLE_STATE_MACHINES, values,
                            reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" +
                                    stateMachineHandle.getStateMachine().getName()+"'", null);

                    stateMachineHandle.getStateMachine().setCurrentState(stateHandle.getState().getName());

                    Log.i(RE_TAG,"Current state set as: '"+stateHandle.getState().getName()
                            +"' in state machine: '"+stateMachineHandle.getStateMachine().getName()+"'");
                    return Status.RE_STATUS_OK;
                }
            }
        }
    }

    public Status setInitialState(StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        if (!Validator.validStateMachineHandle(stateMachineHandle, context)){
            Log.e(RE_TAG, "Failed to set initial State: Bad state machine handle");
            return Status.RE_STATUS_BAD_MACHINE_HANDLE;
        } else {
            if (!Validator.validStateHandle(stateMachineHandle, stateHandle, context)) {
                Log.e(RE_TAG,"Failed to set initial State: Bad state handle");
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
                    Log.e(RE_TAG, "Failed to set initial State: Missing state: '"
                            + stateHandle.getState().getName() + "' in state machine: '"
                            + stateMachineHandle.getStateMachine().getName() + "'");
                    return Status.RE_STATUS_MISSING_STATE;
                } else {
                    check.close();
                    ContentValues values = new ContentValues();

                    values.put(reSQLh.COLUMN_STATE_MACHINE_NAME, stateMachineHandle.getStateMachine().getName());
                    values.put(reSQLh.COLUMN_INITIAL_STATE, stateHandle.getState().getId());
                    values.put(reSQLh.COLUMN_CURRENT_STATE, stateMachineHandle.getStateMachine().getCurrentState());

                    db.update(reSQLh.TABLE_STATE_MACHINES, values,
                            reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" +
                                    stateMachineHandle.getStateMachine().getName()+"'", null);

                    stateMachineHandle.getStateMachine().setCurrentState(stateHandle.getState().getName());

                    Log.i(RE_TAG,"Initial state set as: '"+stateHandle.getState().getName()
                            +"' in state machine: '"+stateMachineHandle.getStateMachine().getName()+"'");
                    return Status.RE_STATUS_OK;
                }
            }
        }
    }

    public Status insertRule(String eventName, String actionStatement, StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        //TODO and verify ruleStatement and ruleName, and check rule isnt duplicate
        if (!Validator.validStateMachineHandle(stateMachineHandle, context)){
            Log.e(RE_TAG,"Failed to add Rule: Bad state machine handle");
            return Status.RE_STATUS_BAD_MACHINE_HANDLE;
        } else {
            if (!Validator.validStateHandle(stateMachineHandle, stateHandle, context)) {
                Log.e(RE_TAG,"Failed to add Rule: Bad state handle");
                return Status.RE_STATUS_BAD_STATE_HANDLE;
            } else {
                String checkQuery = "SELECT "
                        + reSQLh.COLUMN_EVENT_NAME+ " FROM "
                        + reSQLh.TABLE_RULES + " INNER JOIN "
                        + reSQLh.TABLE_STATES + " ON ( "
                        + reSQLh.TABLE_RULES + "."
                        + reSQLh.COLUMN_STATE_ID + " AND "
                        + reSQLh.TABLE_STATES + "."
                        + reSQLh.COLUMN_STATE_ID + " ) WHERE ("
                        + reSQLh.TABLE_STATES + "."
                        + reSQLh.COLUMN_STATE_MACHINE_NAME + " = "
                        + "'"+stateMachineHandle.getStateMachine().getName() + "' AND "
                        + reSQLh.TABLE_RULES + "."
                        + reSQLh.COLUMN_STATE_ID + " = "
                        + "'"+stateHandle.getState().getId() + "' AND "
                        + reSQLh.TABLE_RULES + "."
                        + reSQLh.COLUMN_EVENT_NAME + " = '"
                        + eventName+"')";
                Cursor check = db.rawQuery(checkQuery,null);
                if (check.getCount() != 0) {
                    check.close();
                    Log.e(RE_TAG,"Failed to add Rule: Repeated event in state :'"+stateHandle.getState().getName()
                            +"' in state machine: '"+stateMachineHandle.getStateMachine().getName()+"'");
                    return Status.RE_STATUS_REPEATED_EVENT;
                } else {
                    check.close();
                    RuleDecoder decoder = new RuleDecoder(context);
                    decoder.decode(actionStatement);
                    if (decoder.isValid) {
                        ArrayList<Action> actions = decoder.getActions();
                        ContentValues values = new ContentValues();

                        values.put(reSQLh.COLUMN_STATE_ID,stateHandle.getState().getId());
                        values.put(reSQLh.COLUMN_EVENT_NAME, eventName);

                        long ruleId = db.insert(reSQLh.TABLE_RULES, null,
                                values);

                        for (int i = 0;i<actions.size();i++) {
                            values = new ContentValues();
                            values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME,
                                    actions.get(i).getType());
                            values.put(reSQLh.COLUMN_VALUE,
                                    actions.get(i).getValue());
                            values.put(reSQLh.COLUMN_SOURCE_NAME,
                                    actions.get(i).getSourceName());
                            values.put(reSQLh.COLUMN_RULE_ID,
                                    ruleId);
                            db.insert(reSQLh.TABLE_ACTIONS,null,values);
                        }
                    }

                    Log.i(RE_TAG,"Rule added with event: '"+eventName
                            +"' in state: '"+stateHandle.getState().getName()
                            +"' in state machine: '"+stateMachineHandle.getStateMachine().getName()
                            +"' with action statement: '"+actionStatement+"'");
                    return Status.RE_STATUS_OK;
                }
            }
        }
    }

    public Status initialise() {
        Log.v(DB_TAG,"Action handler table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_ACTIONHANDLERS);
        db.execSQL(reSQLh.TABLE_ACTIONHANDLERS_CREATE);
        Status result = reInitialise();

        ContentValues values = new ContentValues();

        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME, ALERT);

        db.insert(reSQLh.TABLE_ACTIONHANDLERS,null,values);

        values = new ContentValues();

        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME, TIMEOUT);

        db.insert(reSQLh.TABLE_ACTIONHANDLERS,null,values);

        values = new ContentValues();

        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME,EVENT);

        db.insert(reSQLh.TABLE_ACTIONHANDLERS,null,values);

        values = new ContentValues();

        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME,GOTO);

        db.insert(reSQLh.TABLE_ACTIONHANDLERS,null,values);
        return result;
    }

    public Status reInitialise() {
        Log.v(DB_TAG,"State machine table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_STATE_MACHINES);
        db.execSQL(reSQLh.TABLE_STATE_MACHINES_CREATE);

        Log.v(DB_TAG,"State table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_STATES);
        db.execSQL(reSQLh.TABLE_STATES_CREATE);

        Log.v(DB_TAG,"Events table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_RULES);
        db.execSQL(reSQLh.TABLE_RULES_CREATE);

        Log.v(DB_TAG,"Actions table reset");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_ACTIONS);
        db.execSQL(reSQLh.TABLE_ACTIONS_CREATE);

        //db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_GROUPS);
        //db.execSQL(reSQLh.TABLE_GROUPS_CREATE);

        return Status.RE_STATUS_OK;
    }

    //TODO: ANY,ALL or EACH
    public Status createGroup(String groupName, String ruleList) {
        Log.i(RE_TAG,"Group not created");
        return Status.RE_STATUS_OK;
    }

    //todo check not reserved, and not already existing
    public Status registerActionHandler(String actionName) {
        ContentValues values = new ContentValues();
        values.put(reSQLh.COLUMN_ACTIONHANDLER_NAME,actionName);
        try {
            db.insert(reSQLh.TABLE_ACTIONHANDLERS, null, values);
            Log.i(RE_TAG, "Action handler registered with name: '"+actionName+"'");
            return Status.RE_STATUS_OK;
        } catch (Exception e){
            Log.e(RE_TAG, "Action handler already exists: '"+actionName+"'");
            return Status.RE_STATUS_NAME_NOT_UNIQUE;
        }
    }
    //todo add running checking
    public Status raiseEvent(String eventName, String eventSource, String stateMachineName, String stateName) {
        SharedPreferences sp = context.getSharedPreferences(ReConfig.SHARED_PREFERENCES_KEY,Context.MODE_PRIVATE);
        boolean running = sp.getBoolean(ReConfig.RUNNING,false);
        if (running) {
            Log.i(RE_TAG, "Event: '" + eventName + "' with source: '" + eventSource + "' triggered");
            String rawQuery = "SELECT "
                    + reSQLh.TABLE_STATE_MACHINES + "."
                    + reSQLh.COLUMN_STATE_MACHINE_NAME + ", "

                    + reSQLh.TABLE_STATES + "."
                    + reSQLh.COLUMN_STATE_NAME + ", "

                    + reSQLh.TABLE_ACTIONHANDLERS + "."
                    + reSQLh.COLUMN_ACTIONHANDLER_NAME + ", "

                    + reSQLh.TABLE_ACTIONS + "."
                    + reSQLh.COLUMN_VALUE + ", "

                    + reSQLh.TABLE_ACTIONS + "."
                    + reSQLh.COLUMN_SOURCE_NAME + " "

                    + "FROM "
                    + reSQLh.TABLE_ACTIONS + " "

                    + "INNER JOIN "
                    + reSQLh.TABLE_RULES + " "
                    + "ON ("
                    + reSQLh.TABLE_ACTIONS + "." + reSQLh.COLUMN_RULE_ID + " "
                    + "AND "
                    + reSQLh.TABLE_RULES + "." + reSQLh.COLUMN_RULE_ID + ") "

                    + "INNER JOIN "
                    + reSQLh.TABLE_ACTIONHANDLERS + " "
                    + "ON ("
                    + reSQLh.TABLE_ACTIONS + "." + reSQLh.COLUMN_ACTIONHANDLER_NAME + " "
                    + "AND "
                    + reSQLh.TABLE_ACTIONHANDLERS + "." + reSQLh.COLUMN_ACTIONHANDLER_NAME + ") "

                    + "INNER JOIN "
                    + reSQLh.TABLE_STATES + " "
                    + "ON ("
                    + reSQLh.TABLE_STATES + "." + reSQLh.COLUMN_STATE_ID + " "
                    + "AND "
                    + reSQLh.TABLE_RULES + "." + reSQLh.COLUMN_STATE_ID + ") "

                    + "INNER JOIN "
                    + reSQLh.TABLE_STATE_MACHINES + " "
                    + "ON ("
                    + reSQLh.TABLE_STATES + "." + reSQLh.COLUMN_STATE_MACHINE_NAME + " "
                    + "AND "
                    + reSQLh.TABLE_STATE_MACHINES + "." + reSQLh.COLUMN_STATE_MACHINE_NAME + ") "

                    + "WHERE ("
                    + reSQLh.TABLE_RULES + "." + reSQLh.COLUMN_EVENT_NAME + " "
                    + "= "
                    + "'" + eventName.trim() + "') "
                    + "AND ("
                    + reSQLh.TABLE_STATE_MACHINES + "."
                    + reSQLh.COLUMN_CURRENT_STATE + " "
                    + "= "
                    + reSQLh.TABLE_STATES + "."
                    + reSQLh.COLUMN_STATE_ID + ") ";
            if (stateMachineName != null) {
                if (!stateMachineName.isEmpty()) {
                    rawQuery = rawQuery + " AND ("
                            + reSQLh.TABLE_STATE_MACHINES + "."
                            + reSQLh.COLUMN_STATE_MACHINE_NAME
                            + " = '"
                            + stateMachineName.trim() + "')";
                }
            }
            if (stateName != null) {
                if (!stateName.isEmpty()) {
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

            while (!result.isAfterLast()) {

                status = handleAction(result.getString(result.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME)),
                        result.getString(result.getColumnIndex(reSQLh.COLUMN_STATE_NAME)),
                        result.getString(result.getColumnIndex(reSQLh.COLUMN_ACTIONHANDLER_NAME)),
                        result.getString(result.getColumnIndex(reSQLh.COLUMN_VALUE)),
                        result.getString(result.getColumnIndex(reSQLh.COLUMN_SOURCE_NAME)),
                        context);

                result.moveToNext();
            }
            Log.i(RE_TAG, "Event: '" + eventName + "' with source: '" + eventSource + "' handled");
            return status;
        } else {
            return Status.RE_STATUS_NOT_RUNNING;
        }
    }
    //todo add action sources; add timeout; add cancel timeout
    private Status handleAction(String stateMachineName, String stateName , String actionHandler,
                                String value, String source, Context context) {

        Log.v(RE_TAG,"Action: '"+ actionHandler
                +"' with parameter: '"+value+"' from:" +
                " '"+source+"' triggered");
        switch (actionHandler) {
            case ALERT: {
                ReEvent reEvent = new ReEvent(context);
                return reEvent.reRaiseAlert(value, null);
            }
            case GOTO:
                return reGoTo(stateMachineName, value, context);
            case TIMEOUT:
                return reTimeout(value,stateMachineName,stateName,context);
            case EVENT: {
                ReEvent reEvent = new ReEvent(context);
                return reEvent.reRaiseEvent(value, source, context);
            }
            default: {
                ReEvent reEvent = new ReEvent(context);
                return reEvent.reRaiseCustomAction(actionHandler, value);
            }
        }
    }

    private Status reTimeout(String value, final String stateMachineName, final String stateName,Context context) {
        Timer timer = new Timer();

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                raiseEvent(TIMEOUT,null,stateMachineName,stateName);
            }
        },Integer.parseInt(value)*1000);

        return Status.RE_STATUS_OK;
    }

    private Status reGoTo(String stateMachineName, String value, Context context) {
        ContentValues values = new ContentValues();
        //todo validate value add log statement
        values.put(reSQLh.COLUMN_CURRENT_STATE, value);

        db.update(reSQLh.TABLE_STATE_MACHINES, values,
                reSQLh.COLUMN_STATE_MACHINE_NAME+" = "+stateMachineName,null);

        raiseEvent(ENTER,null,stateMachineName,null);
        return Status.RE_STATUS_OK;
    }

    public Status shutdown() {
        Log.v(DB_TAG,"State machine table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_STATE_MACHINES);

        Log.v(DB_TAG,"State table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_STATES);

        Log.v(DB_TAG,"Events table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_RULES);

        Log.v(DB_TAG,"Actions table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_ACTIONS);

        Log.v(DB_TAG,"Action handler table deleted");
        db.execSQL("DROP TABLE IF EXISTS " + reSQLh.TABLE_ACTIONHANDLERS);
        return Status.RE_STATUS_OK;
    }

    public Status setCurrentStates() {
        String rawQuery= "SELECT "
                + reSQLh.COLUMN_INITIAL_STATE+", "
                + reSQLh.COLUMN_CURRENT_STATE+", "
                + reSQLh.COLUMN_STATE_MACHINE_NAME
                + " FROM "
                + reSQLh.TABLE_STATE_MACHINES
                + " WHERE (("
                + reSQLh.COLUMN_INITIAL_STATE
                + " IS NULL ) OR ("
                + reSQLh.COLUMN_INITIAL_STATE
                + " = ''))";
        Cursor result=db.rawQuery(rawQuery,null);
        result.moveToFirst();
        while (!result.isAfterLast()) {
            StateHandle stateHandle = new StateHandle();
            stateHandle.load(String.valueOf(result.getInt(result.getColumnIndex(reSQLh.COLUMN_INITIAL_STATE))),context);
            StateMachineHandle stateMachineHandle = new StateMachineHandle();
            stateMachineHandle.load(String.valueOf(result.getInt(result.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME))),context);
            setCurrentState(stateHandle, stateMachineHandle);
            Log.v(DB_TAG,"Initial state set as current state in: "+result.getString(result.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME)));
            result.moveToNext();
        }
        return Status.RE_STATUS_OK;
    }
}
