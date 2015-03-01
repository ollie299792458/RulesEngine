package com.ollieapps.rulesengine.rulesengine;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.database.DataSource;
import com.ollieapps.rulesengine.rulesengine.constants.Constants;
import com.ollieapps.rulesengine.rulesengine.constants.Status;

/**
 * @author Oliver Black
 * @version 1.0.0
 *
 * Rules Engine event handling class, used when the
 * Rules Engine is running to:
 * <ul>
 *     <li> Raise events to the Rules Engine
 *     {@link #reRaiseEvent(String, String, Context)} </li>
 *     <li> Receive alerts from the Rules Engine
 *     {@link #reRaiseAlert(String, String)} </li>
 *     <li> Receive custom actions from the Rules Engine
 *     {@link #reRaiseCustomAction(String, String)}</li>
 * </ul>
 * The {@link #reRaiseAlert(String, String)} and {@link #reRaiseCustomAction(String, String)} methods
 * should be filled in by the user as they require.
 * {@see ReConfig reConfig}
 */
public class ReEvent {
    private boolean running;
    private boolean initialised;

    /**
     * Constructor that retrieves the current status of the Rules Engine
     * (running and/or initialised) from {@link android.content.SharedPreferences}
     * @param context of your application
     */
    public ReEvent(Context context){
        SharedPreferences sp = context.getSharedPreferences(Constants.SHARED_PREFERENCES_KEY,Context.MODE_PRIVATE);
        initialised = sp.getBoolean(Constants.INITIALISED,false);
        running = sp.getBoolean(Constants.RUNNING,false);
    }

    /**
     * Method that when called by the user attempts to raise an event with the
     * name and source specified to the Rules Engine, the effect of which can be
     * inferred from the return value, or seen in more detail in the log.
     * <p>
     * When the event is raised, the Rules Engine will attempt to trigger any
     * action associated with that event, and then any events associated with
     * those. This means, if an error is passed back, it may refer to a completely
     * different event to this one, so you should check the log for more detail.
     * <p>
     * The Rules Engine must be running ({@link ReConfig#reStart(android.content.Context)}),
     * and be initialised ({@link ReConfig#reInitialise(android.content.Context)}).
     *
     * @param eventName the event to raise, should have already been registered with
     *                  the Rules Engine, using {@link ReConfig}.
     * @param eventSource the source of the event, should be representative of the
     *                    real world context of the event
     * @param context of your application
     * @return the result of the event, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reRaiseEvent(String eventName, String eventSource, Context context){
        if (initialised&&running) {
            DataSource ds = new DataSource();
            ds.open(context);
            Status result = ds.raiseEvent(eventName, eventSource, null,null);
            ds.close();
            return result;
        } else if (initialised){
            Log.e(Constants.RE_TAG, "Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        } else {
            Log.i(Constants.RE_TAG,"Rules Engine isn't running");
            return Status.RE_STATUS_NOT_RUNNING;
        }
    }

    /**
     * Method that is called by the Rules Engine when an action with the
     * action handler 'ALERT' is triggered, this method should be filled
     * in by the user.
     * <p>
     * If the method doesn't return <code>RE_STATUS_OK</code>, the Rules
     * Engine will interpret this as an error, and will cancel the processing
     * of actions, returning the status to whichever method ultimately
     * triggered the alert.
     *
     * @param alertName the alert triggered by the Rules Engine
     * @param alertSource the ultimate source of the alert
     * @return should return <code>RE_STATUS_OK</code> ({@link Status}) - else the Rules Engine
     * will cancel all current actions - unless the user aims to do this
     */
    public Status reRaiseAlert(String alertName, String alertSource){
        Log.d("ALERT",alertName+", from "+alertSource);
        return Status.RE_STATUS_OK;
    }

    /**
     * Method that is called by the Rules Engine when a custom action
     * handler is triggered, this method should be filled in by the
     * user.
     * <p>
     * If the method doesn't return <code>RE_STATUS_OK</code>, the Rules
     * Engine will interpret this as an error, and will cancel the processing
     * of actions, returning the status to whichever method ultimately
     * triggered the action.
     *
     * @param handlerName the custom action handler triggered
     * @param value the value the custom action handler was triggered with
     * @return should return <code>RE_STATUS_OK</code> ({@link Status})- else the Rules Engine
     * will cancel all current actions - unless the user aims to do this
     */
    public Status reRaiseCustomAction(String handlerName, String value){
        Log.d(handlerName,value);
        return Status.RE_STATUS_OK;
    }
}
