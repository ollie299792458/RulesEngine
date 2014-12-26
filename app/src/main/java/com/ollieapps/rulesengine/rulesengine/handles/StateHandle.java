package com.ollieapps.rulesengine.rulesengine.handles;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.enumerations.Status;
import com.ollieapps.rulesengine.rulesengine.internal.State;

/**
 * Created by Oliver on 08/10/2014.
 */
public class StateHandle extends AbstractHandle {

    public void setState(State state){
        super.setHandle(state);
    }

    public State getState(){
        return (State) super.getHandle();
    }

    public String save(){
        String key = String.valueOf(getState().getId());
        return key;
    }

    public Status load(String key, Context context){
        long id = 0;
        try {
            id = Long.parseLong(key);
        } catch (Exception e){
            return Status.RE_STATUS_BAD_KEY;
        }
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(reSQLh.TABLE_STATE_MACHINES,
                new String[]{
                        reSQLh.COLUMN_STATE_NAME,
                        reSQLh.COLUMN_STATE_MACHINE_NAME},
                reSQLh.COLUMN_STATE_MACHINE_NAME + " = " + key,
                null, null, null, null);
        if (cursor.getCount()!=1){
            cursor.close();
            return Status.RE_STATUS_BAD_KEY;
        } else {
            cursor.moveToFirst();
            setState(new State(id,
                    cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_STATE_NAME)),
                    cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME))));
            cursor.close();
            return Status.RE_STATUS_OK;
        }
    }
}
