package com.ollieapps.rulesengine.rulesengine.handles;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.constants.Constants;
import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.constants.Status;
import com.ollieapps.rulesengine.rulesengine.internal.StateMachine;

/**
 * @author Oliver Black
 *
 * State machine handles are used as a referrence to state machines in the Rules Engine.
 * They are created by the user, who passes them to the Rules Engine unassigned.
 * The Rules Engine assigns them a value by calling {@link #setStateMachine(StateMachine)} with a
 * valid state machine, which mutates them into a valid handle.
 * <p>
 * They are then used by the user to add rules and states. If the user requires to
 * save the handle for later use a {@link #save()} is supplied, which provides a 'key' which
 * the user can use to recreate the handle later, using the {@link #load(String, android.content.Context)} method.
 * The 'key' is actually just the name of the state machine in the database.
 */
public class StateMachineHandle extends AbstractHandle {

    /**
     * Associate the handle with a state machine
     * @param stateMachine the state machine to be associated with the handle
     */
    public void setStateMachine(StateMachine stateMachine) {
        setHandle(stateMachine);
    }

    /**
     * Get the state machine associated with the handle
     * @return the state machine associated with the handle
     */
    public StateMachine getStateMachine(){
        return (StateMachine) getHandle();
    }

    /**
     * Save the currently associated state machine
     * @return the key for retrieving the state machine (the name of the state machine)
     */
    public String save(){
        if (isNull()){
            Log.e(Constants.HANDLE_TAG,"State machine handle not saved as handle is invalid");
            return null;
        } else {
            Log.v(Constants.HANDLE_TAG,"State machine handle saved with key: '"+getStateMachine().getName()+"'");
            return getStateMachine().getName();
        }
    }

    /**
     * Load a new state machine association, based on the key passed
     * @param key the key of the state machine to be associated
     * @param context of your application
     * @return the result of the loading, <code>RE_STATUS_OK</code>
     * on success, and an appropriate status on failure ({@link Status})
     */
    public Status load(String key, Context context){
        //lookup key in database, to see it valid
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(reSQLh.TABLE_STATE_MACHINES,
                new String[]{
                        reSQLh.COLUMN_INITIAL_STATE,
                        reSQLh.COLUMN_CURRENT_STATE},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" + key+"'",
                null, null, null, null);
        if (cursor.getCount()!=1){
            cursor.close();
            //if key doesn't point to a state, log failure
            Log.e(Constants.HANDLE_TAG,"State machine handle not loaded as key is invalid");
            return Status.RE_STATUS_BAD_KEY;
        } else {
            cursor.moveToFirst();
            //use the database result to fill in the rest of the facts about the state
            setStateMachine(new StateMachine(key,
                    cursor.getLong(cursor.getColumnIndex(reSQLh.COLUMN_CURRENT_STATE)),
                    cursor.getLong(cursor.getColumnIndex(reSQLh.COLUMN_INITIAL_STATE))));
            cursor.close();
            //log success
            Log.v(Constants.HANDLE_TAG,"State machine handle loaded with key: '"+key+"'");
            return Status.RE_STATUS_OK;
        }
    }
}
