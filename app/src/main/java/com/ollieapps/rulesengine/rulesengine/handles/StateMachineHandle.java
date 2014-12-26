package com.ollieapps.rulesengine.rulesengine.handles;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.enumerations.Status;
import com.ollieapps.rulesengine.rulesengine.internal.StateMachine;

/**
 * Created by Oliver on 08/10/2014.
 */
public class StateMachineHandle extends AbstractHandle {

    public void setStateMachine(StateMachine stateMachine) {
        setHandle(stateMachine);
    }

    public StateMachine getStateMachine(){
        return (StateMachine) getHandle();
    }

    public String save(){
        String key = getStateMachine().getName();
        return key;
    }

    public Status load(String key, Context context){
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(reSQLh.TABLE_STATE_MACHINES,
                new String[]{
                        reSQLh.COLUMN_INITIAL_STATE,
                        reSQLh.COLUMN_CURRENT_STATE},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = " + key,
                null, null, null, null);
        if (cursor.getCount()!=1){
            cursor.close();
            return Status.RE_STATUS_BAD_KEY;
        } else {
            cursor.moveToFirst();
            setStateMachine(new StateMachine(key,
                    cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_CURRENT_STATE)),
                    cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_INITIAL_STATE))));
            cursor.close();
            return Status.RE_STATUS_OK;
        }
    }
}
