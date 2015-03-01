package com.ollieapps.rulesengine.rulesengine.libraries;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;

/**
 * @author Oliver Black
 *
 * Library used by the Rules Engine to validate handles.
 */
public class Validator {
    /**
     * Validates a state machine handle
     * @param stateMachineHandle handle to be validated
     * @param context of calling application
     * @return true if handle is valid
     */
    public static boolean validStateMachineHandle(StateMachineHandle stateMachineHandle,Context context) {
        //look up name of state machine in database
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(reSQLh.TABLE_STATE_MACHINES,
                new String[]{reSQLh.COLUMN_STATE_MACHINE_NAME},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" + stateMachineHandle.getStateMachine().getName()+"'",
                null,null,null,null);
        cursor.moveToFirst();
        //silly but functional, if state machine with name exists, return true
        if (cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME))
                .equals(stateMachineHandle.getStateMachine().getName())) {
            cursor.close();
            return true;
        } else {
            cursor.close();
            return false;
        }
    }

    /**
     * Validates a state handle, using a state machine handle
     * @param stateMachineHandle valid state machine
     * @param stateHandle handle to be validated
     * @param context of calling application
     * @return true if state handle is valid
     */
    public static boolean validStateHandle(StateMachineHandle stateMachineHandle, StateHandle stateHandle, Context context) {
        //look up name of valid state machine handle, state handle name and state handle id in database
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(reSQLh.TABLE_STATES,
                new String[]{reSQLh.COLUMN_STATE_MACHINE_NAME,
                        reSQLh.COLUMN_STATE_NAME},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = '" + stateMachineHandle.getStateMachine().getName() +"' AND "
                        + reSQLh.COLUMN_STATE_NAME + " = '" + stateHandle.getState().getName()+"' AND "
                        + reSQLh.COLUMN_STATE_ID + " = '" + stateHandle.getState().getId()+"'",
                null,null,null,null);
        cursor.moveToFirst();
        if (cursor.getCount()!=1) {
            //if it doesn't exist, return false
            cursor.close();
            return false;
        } else {
            //if it does exist return true
            cursor.close();
            return true;
        }
    }
}
