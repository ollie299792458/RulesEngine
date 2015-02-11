package com.ollieapps.rulesengine.rulesengine.handles;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.enumerations.Status;
import com.ollieapps.rulesengine.rulesengine.internal.State;

/**
 * Created by Oliver on 08/10/2014.
 */
public class StateHandle extends AbstractHandle {

    public void setState(State state){
        setHandle(state);
    }

    public State getState() { return (State) getHandle();
    }

    public String save(){
        if (isNull()){
            Log.e(HANDLE_TAG,"State handle not saved as handle is invalid");
            return null;
        } else {
            Log.v(HANDLE_TAG,"State handle saved with key: "+String.valueOf(getState().getId())+"'");
            return String.valueOf(getState().getId());
        }
    }

    public Status load(String key, Context context){
        long id = 0;
        try {
            id = Long.parseLong(key);
        } catch (Exception e){
            Log.e(HANDLE_TAG,"State handle not loaded as key is invalid");
            return Status.RE_STATUS_BAD_KEY;
        }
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
            Log.e(HANDLE_TAG,"State handle not loaded as key is invalid");
            return Status.RE_STATUS_BAD_KEY;
        } else {
            cursor.moveToFirst();
            setState(new State(id,
                    cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_STATE_NAME)),
                    cursor.getString(cursor.getColumnIndex(reSQLh.COLUMN_STATE_MACHINE_NAME))));
            cursor.close();
            Log.v(HANDLE_TAG,"State handle loaded with key: '"+key+"'");
            return Status.RE_STATUS_OK;
        }
    }
}
