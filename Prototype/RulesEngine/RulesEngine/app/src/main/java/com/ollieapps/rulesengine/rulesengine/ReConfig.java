package com.ollieapps.rulesengine.rulesengine;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.database.DataSource;
import com.ollieapps.rulesengine.rulesengine.enumerations.Status;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;
import com.ollieapps.rulesengine.rulesengine.libraries.ScriptDecoder;

/**
 * Created by Oliver on 08/10/2014.
 */
public class ReConfig {

    private DataSource dataSource;

    public static final String SHARED_PREFERENCES_KEY = "Rhenium";
    public static final String INITIALISED = "initialised";
    public static final String RUNNING = "running";
    public static final String SCRIPT_TITLE = "scriptTitle";
    public static final String SCRIPT_VERSION = "scriptVersion";

    private boolean running;
    private boolean initialised;

    private String scriptTitle;
    private String scriptVersion;

    public ReConfig(Context context){
        SharedPreferences sp = context.getSharedPreferences(SHARED_PREFERENCES_KEY,Context.MODE_PRIVATE);
        initialised = sp.getBoolean(INITIALISED,false);
        running = sp.getBoolean(RUNNING,false);
        scriptTitle = sp.getString(SCRIPT_TITLE,null);
        scriptVersion = sp.getString(SCRIPT_VERSION,null);
        Log.v(DataSource.RE_TAG,"ReConfig initialised");
    }

    public Status reInitialise(Context context) {
        if (!running) {

            initialised = true;
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.initialise();
            dataSource.close();

            SharedPreferences sp = context.getSharedPreferences(SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putBoolean(INITIALISED, true);
            e.apply();

            Log.i(DataSource.RE_TAG,"Rules Engine initialised");
            return result;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        }
    }

    public Status reShutdown(Context context) {
        if (!running&&initialised){
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.shutdown();
            dataSource.close();

            SharedPreferences sp = context.getSharedPreferences(SHARED_PREFERENCES_KEY,Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putBoolean(INITIALISED, false);
            e.apply();

            Log.i(DataSource.RE_TAG,"Rules Engine shutdown");
            return result;
        } else if (initialised){
            Log.e(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    public Status reReinitialise(Context context) {
        if (initialised&&!running) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.reInitialise();
            dataSource.close();
            Log.i(DataSource.RE_TAG,"Rules engine reinitialised");
            return result;
        } else if (initialised){
            Log.e(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    //todo set current state
    //todo add log stuff
    public Status reStart(Context context) {
        if (!running&&initialised) {
            running = true;
            SharedPreferences sp = context.getSharedPreferences(SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putBoolean(RUNNING, true);
            e.apply();
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.setCurrentStates();
            dataSource.close();
            Log.i(DataSource.RE_TAG,"Rules engine started");
            return result;
        }  else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is already running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    public Status reStop(Context context) {
        if (running&&initialised) {
            running = false;
            SharedPreferences sp = context.getSharedPreferences(SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putBoolean(RUNNING, false);
            e.apply();
            Log.i(DataSource.RE_TAG,"Rules engine stopped");
            return Status.RE_STATUS_OK;
        } else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is already stopped");
            return Status.RE_STATUS_NOT_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    public Status reCreateStateMachine(String stateMachineName, StateMachineHandle stateMachineHandle, Context context) {
        if (!running&&initialised) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.insertStateMachine(stateMachineName,stateMachineHandle);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    public Status reAddState(String stateName, StateMachineHandle stateMachineHandle, StateHandle stateHandle, Context context) {
        if (!running&&initialised) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.insertState(stateName,stateMachineHandle,stateHandle,context);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    public Status reSetInitialState(StateHandle stateHandle, StateMachineHandle stateMachineHandle, Context context) {
        if (!running&&initialised){
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.setInitialState(stateHandle, stateMachineHandle);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }
    public Status reAddRule(String eventName, String actionStatement, StateHandle stateHandle, StateMachineHandle stateMachineHandle, Context context) {
        if (!running&&initialised) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.insertRule(eventName,actionStatement,stateHandle,stateMachineHandle);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }
    public Status reAddGroup(String groupName, String ruleList, Context context) {
        if (!running&&initialised) {
        //todo fix this bs
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.createGroup(groupName,ruleList);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }
    public Status reRegisterActionHandler(String actionName, Context context) {
        if (!running&&initialised) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.registerActionHandler(actionName);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    public Status reAcceptScript(String fileName, Context context) {
        if (!running&&initialised) {
            ScriptDecoder scriptDecoder = new ScriptDecoder(fileName,context);
            scriptDecoder.decode();
            scriptTitle=scriptDecoder.scriptTitle;
            scriptVersion=scriptDecoder.scriptVersion;
            return Status.RE_STATUS_OK;
        }  else if (initialised){
            Log.i(DataSource.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(DataSource.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    public String reGetScriptTitle(){
        return scriptTitle;
    }

    public String reGetScriptVersion(){
        return scriptVersion;
    }
}
