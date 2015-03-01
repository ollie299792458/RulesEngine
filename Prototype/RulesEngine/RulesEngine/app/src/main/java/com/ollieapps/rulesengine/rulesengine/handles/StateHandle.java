package com.ollieapps.rulesengine.rulesengine.handles;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.constants.Constants;
import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.constants.Status;
import com.ollieapps.rulesengine.rulesengine.internal.State;

/**
 * @author Oliver Black
 *
 * State handles are used as a referrence to states in the Rules Engine. They are created by the
 * user, who passes them to the Rules Engine unassigned. The Rules Engine assigns them a value by
 * calling {@link #setState(State)} with a valid state, which mutates them into a valid handle.
 * <p>
 * They are then used by the user to add rules and set initial states. If the user requires to
 * save the handle for later use a {@link #save()} is supplied, which provides a 'key' which
 * the user can use to recreate the handle later, using the {@link #load(String, android.content.Context)} method.
 * The 'key' is actually just the Id of the state in the database.
 */
public class StateHandle extends AbstractHandle {

    /**
     * Associate the handle with a state.
     * @param state the state to be associated with the handle
     */
    public void setState(State state){
        setHandle(state);
    }

    /**
     * Get the state associated with the handle
     * @return the state associated with the handle
     */
    public State getState() { return (State) getHandle();
    }

    /**
     * Save the currently associated state
     * @return the key for retrieving the state (the Id of the state)
     */
    public String save(){
        if (isNull()){
            Log.e(Constants.HANDLE_TAG,"State handle not saved as handle is invalid");
            return null;
        } else {
            Log.v(Constants.HANDLE_TAG,"State handle saved with key: "+String.valueOf(getState().getId())+"'");
            return String.valueOf(getState().getId());
        }
    }

    /**
     * Load a new state association, based on the key passed
     * @param key the key of the state to be associated
     * @param context of your application
     * @return the result of the loading, <code>RE_STATUS_OK</code>
     * on success, and an appropriate status on failure ({@link Status})
     */
    public Status load(String key, Context context){
        long id = 0;
        //try to parse key
        try {
            id = Long.parseLong(key);
        } catch (Exception e){
            //if fails, log failure
            Log.e(Constants.HANDLE_TAG,"State handle not loaded as key is invalid");
            return Status.RE_STATUS_BAD_KEY;
        }
        //lookup key in database, to see it valid
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(reSQLh.TABLE_STATES,
                new String[]{
                        reSQLh.COLUMN_STATE_ID,
                        reSQLh.COLUMN_STATE_NAME,
                        reSQLh.COLUMN_STATE_MACHINE_NAME},
                reSQLh.COLUMN_STATE_ID + " = '" + key+"'",
                null, null, null, null);
        if (cursor.getCount()!=1){
            cursor.close();
            //if key doesn't point to a state, log failure
            Log.e(Constants.HANDLE_TAG,"State handle not loaded as key is invalid");
            return Status.RE_STATUS_BAD_KEY;
        } else {
            cursor.moveToFirst();
            //use the database result to fill in the rest of the facts about the state
            setState(new State(id,
                    cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_STATE_NAME)),
                    cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME))));
            cursor.close();
            //log success
            Log.v(Constants.HANDLE_TAG,"State handle loaded with key: '"+key+"'");
            return Status.RE_STATUS_OK;
        }
    }
}
