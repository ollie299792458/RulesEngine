package com.ollieapps.rulesengine.rulesengine;

import android.content.Context;
import android.content.SharedPreferences;

import com.ollieapps.rulesengine.rulesengine.database.DataSource;
import com.ollieapps.rulesengine.rulesengine.enumerations.Status;

/**
 * Created by Oliver on 24/12/2014.
 */

//todo decide on implementation
public class ReEvent {
    private boolean running;
    private boolean initialised;

    public ReEvent(Context context){
        SharedPreferences sp = context.getSharedPreferences(ReConfig.SHARED_PREFERENCES_KEY,Context.MODE_PRIVATE);
        initialised = sp.getBoolean(ReConfig.INITIALISED,false);
        running = sp.getBoolean(ReConfig.RUNNING,false);
    }

    public Status reRaiseEvent(String eventName, String eventSource, Context context){
        if (initialised&&running) {
            DataSource ds = new DataSource();
            ds.open(context);
            Status result = ds.raiseEvent(eventName, eventSource, null,null);
            ds.close();
            return result;
        } else if (initialised){
            return Status.RE_STATUS_NOT_INITIALISED;
        } else {
            return Status.RE_STATUS_IS_RUNNING;
        }
    }

    public Status reRaiseAlert(String alertName, String alertSource){
        return Status.RE_STATUS_OK;
    }

    public Status reRaiseCustomAction(String handlerName, String value){
        return Status.RE_STATUS_OK;
    }
}
