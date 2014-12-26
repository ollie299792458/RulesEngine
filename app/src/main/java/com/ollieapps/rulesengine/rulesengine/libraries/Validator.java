package com.ollieapps.rulesengine.rulesengine.libraries;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;

/**
 * Created by Oliver on 23/12/2014.
 */
public class Validator {
    public static boolean validStateMachineHandle(StateMachineHandle stateMachineHandle,Context context) {
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(reSQLh.TABLE_STATE_MACHINES,
                new String[]{reSQLh.COLUMN_STATE_MACHINE_NAME,
                        reSQLh.COLUMN_CURRENT_STATE,
                        reSQLh.COLUMN_INITIAL_STATE},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = " + stateMachineHandle.getStateMachine().getName() +" AND "
                + reSQLh.COLUMN_INITIAL_STATE + " = " + stateMachineHandle.getStateMachine().getInitialState(),
                null,null,null,null);
        if (cursor.getColumnCount()!=1) {
            cursor.close();
            return false;
        } else {
            cursor.close();
            return true;
        }
    }

    public static boolean validStateHandle(StateMachineHandle stateMachineHandle, StateHandle stateHandle, Context context) {
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(reSQLh.TABLE_STATES,
                new String[]{reSQLh.COLUMN_STATE_MACHINE_NAME,
                        reSQLh.COLUMN_STATE_NAME},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = " + stateMachineHandle.getStateMachine().getName() +" AND "
                        + reSQLh.COLUMN_STATE_NAME + " = " + stateHandle.getState().getName()+" AND "
                        + reSQLh.COLUMN_STATE_ID + " = " + stateHandle.getState().getId(),
                null,null,null,null);
        if (cursor.getColumnCount()!=1) {
            cursor.close();
            return false;
        } else {
            cursor.close();
            return true;
        }
    }
}
