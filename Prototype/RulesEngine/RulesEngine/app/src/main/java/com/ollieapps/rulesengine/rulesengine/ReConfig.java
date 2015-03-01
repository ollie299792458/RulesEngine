package com.ollieapps.rulesengine.rulesengine;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.database.DataSource;
import com.ollieapps.rulesengine.rulesengine.constants.Constants;
import com.ollieapps.rulesengine.rulesengine.constants.Status;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;
import com.ollieapps.rulesengine.rulesengine.libraries.ScriptDecoder;

/**
 * @author Oliver Black
 * @version 1.0.0
 *
 * Rules Engine configuration class, used when the Rules
 * Engine is stopped to create state machines by
 * either of these two methods:
 * <ul>
 *     <li>Calling functions</li>
 *     <li>Reading from a script file</li>
 * </ul>
 */
public class ReConfig {

    private DataSource dataSource;

    private boolean running;
    private boolean initialised;

    private String scriptTitle;
    private String scriptVersion;

    /**
     * Constructor that retrieves the current status of the Rules
     * Engine from {@link android.content.SharedPreferences}
     * @param context of your application
     */
    public ReConfig(Context context){
        SharedPreferences sp = context.getSharedPreferences(Constants.SHARED_PREFERENCES_KEY,Context.MODE_PRIVATE);
        initialised = sp.getBoolean(Constants.INITIALISED,false);
        running = sp.getBoolean(Constants.RUNNING,false);
        scriptTitle = sp.getString(Constants.SCRIPT_TITLE,null);
        scriptVersion = sp.getString(Constants.SCRIPT_VERSION,null);
        Log.v(Constants.RE_TAG,"ReConfig initialised");
    }

    /**
     * Method for initialising the Rules Engine. It deletes all
     * state machines, states, rules, actions and action handlers
     * (if any exist). It then recreates the Rules Engine database;
     * registering the built in action handlers.
     * <p>
     * Will delete all state machines added to the Rules Engine,
     * including action handlers.
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}).
     *
     * @param context of your application
     * @return the result of the initialisation, <code>RE_STATUS_OK</code>
     * on success, and an appropriate status on failure ({@link Status})
     */
    public Status reInitialise(Context context) {
        if (!running) {

            initialised = true;
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.initialise();
            dataSource.close();

            SharedPreferences sp = context.getSharedPreferences(Constants.SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putBoolean(Constants.INITIALISED, true);
            e.apply();

            Log.i(Constants.RE_TAG,"Rules Engine initialised");
            return result;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        }
    }

    /**
     * Method for shutting down or 'deinitialising' the Rules Engine.
     * Deletes all state machines (including action handlers), and
     * {@link #reInitialise(android.content.Context)} must be called before any
     * other calls can be made.
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and have been initialised ({@link #reInitialise(android.content.Context)}).
     *
     * @param context of your application
     * @return the result of the shutdown, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reShutdown(Context context) {
        if (!running&&initialised){
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.shutdown();
            dataSource.close();

            SharedPreferences sp = context.getSharedPreferences(Constants.SHARED_PREFERENCES_KEY,Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putBoolean(Constants.INITIALISED, false);
            e.apply();

            Log.i(Constants.RE_TAG,"Rules Engine shutdown");
            return result;
        } else if (initialised){
            Log.e(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Method for reinitialising the Rules Engine. It deletes all
     * state machines, states, rules and actions. It then recreates
     * these parts of the Rules Engine database.
     * <p>
     * Will delete all state machines added to the Rules Engine,
     * except built in action handlers, and those added using
     * {@link #reRegisterActionHandler(String, android.content.Context)}
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and have been initialised ({@link #reInitialise(android.content.Context)}).
     *
     * @param context of your application
     * @return the result of the reinitialisation, <code>RE_STATUS_OK</code>
     * on success, and an appropriate status on failure ({@link Status})
     */
    public Status reReinitialise(Context context) {
        if (initialised&&!running) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.reInitialise();
            dataSource.close();
            Log.i(Constants.RE_TAG,"Rules engine reinitialised");
            return result;
        } else if (initialised){
            Log.e(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Starts the Rules Engine, no further configuration calls can
     * be made until {@link #reStop(android.content.Context)} is called.
     * Enables calls to {@link ReEvent} to be made.
     * <p>
     * Looks through the Rules Engine database, and sets the current
     * state of any state machines without one to be their initial
     * state.
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and be initialised ({@link #reInitialise(android.content.Context)}).
     *
     * @param context of your application
     * @return the result of starting, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reStart(Context context) {
        if (!running&&initialised) {
            running = true;
            SharedPreferences sp = context.getSharedPreferences(Constants.SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putBoolean(Constants.RUNNING, true);
            e.apply();
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.setCurrentStates();
            dataSource.close();
            Log.i(Constants.RE_TAG,"Rules engine started");
            return result;
        }  else if (initialised){
            Log.i(Constants.RE_TAG,"Rules Engine is already running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Stops the Rules Engine, no further calls to {@link ReEvent}
     * must be made until {@link #reStart(android.content.Context)} is called.
     * Enables configuration calls to the Rules Engine to be made.
     * <p>
     * Does not reset the state machines to their initial state, keeps
     * them in their current state.
     * <p>
     * The Rules Engine must be running ({@link #reStart(android.content.Context)}),
     * and be initialised ({@link #reInitialise(android.content.Context)}).
     *
     * @param context of your application
     * @return the result of stopping, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reStop(Context context) {
        if (running&&initialised) {
            running = false;
            SharedPreferences sp = context.getSharedPreferences(Constants.SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putBoolean(Constants.RUNNING, false);
            e.apply();
            Log.i(Constants.RE_TAG,"Rules engine stopped");
            return Status.RE_STATUS_OK;
        } else if (initialised){
            Log.i(Constants.RE_TAG,"Rules Engine is already stopped");
            return Status.RE_STATUS_NOT_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Adds a state machine to the Rules Engine with the name
     * specified. The name must be unique.
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and be initialised ({@link #reInitialise(android.content.Context)}).
     *
     * @param stateMachineName the name of the state machine to be added
     * @param stateMachineHandle a handle that is mutated to become
     *                           attached to the state machine created
     *                           and is required when adding states and
     *                           rules to the state machine
     * @param context of your application
     * @return the result of the state machine creation, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reCreateStateMachine(String stateMachineName, StateMachineHandle stateMachineHandle, Context context) {
        if (!running&&initialised) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.insertStateMachine(stateMachineName,stateMachineHandle);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Adds a state to the state machine specified by the handle,
     * with the name specified. The state name must be unique,
     * within the state machine.
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and be initialised ({@link #reInitialise(android.content.Context)}).
     * <p>
     * The <code>stateMachineHandle</code> must be valid, either by using
     * its <code>load()</code> method, or by using it after mutation by another
     * Rules engine method.
     *
     * @param stateName the name of the state to be added
     * @param stateMachineHandle a handle referring to the state machine that
     *                           the state is to be added to
     * @param stateHandle a handle that is mutated to become
     *                    attached to the state created and is required
     *                    when adding rules to the state and when setting
     *                    initial states
     * @param context of your application
     * @return the result of the state creation, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reAddState(String stateName, StateMachineHandle stateMachineHandle, StateHandle stateHandle, Context context) {
        if (!running&&initialised) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.insertState(stateName,stateMachineHandle,stateHandle,context);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Sets the initial state in the state machine specified
     * by the handle to be the state specified by the handle.
     * <p>
     * If the state machine has been created since the last
     * time {@link #reStart(android.content.Context)} was called,
     * the initial state specified here will become the current state
     * next time <code>reStart</code> is called. If it has been
     * in existence for longer, this method will have no visible
     * effect (as the state machine already has a current state).
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and be initialised ({@link #reInitialise(android.content.Context)}).
     * <p>
     * All handles must be valid, either by using their <code>load()</code>
     * method, or by using them after mutation by another
     * Rules engine method.
     *
     * @param stateHandle a handle referring to the state that is to be made
     *                    the initial state
     * @param stateMachineHandle a handle referring to the state machine that
     *                           the initial state is to be set in
     * @param context of your application
     * @return the result of the initial state setting, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reSetInitialState(StateHandle stateHandle, StateMachineHandle stateMachineHandle, Context context) {
        if (!running&&initialised){
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.setInitialState(stateHandle, stateMachineHandle);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Adds a rule triggered by the event specified, to the
     * state specified, in the state machine specified; that,
     * when triggered, performs the actions specified.
     * <p>
     * The <code>actionStatement</code> must be a valid action
     * statement, meaning it must take one of the following forms:
     * <ul>
     *     <li>GOTO "state-name" ; e.g. GOTO "open" </li>
     *     <li>ALERT "alert-text" ; e.g. ALERT "DoorOpened"</li>
     *     <li>TIMEOUT seconds ; e.g. TIMEOUT 10</li>
     *     <li>EVENT "event-name" ; e.g. EVENT "KnockOnDoor"</li>
     *     <li>CustomActionHandler "text" ; e.g. CREAK "Loud" (the action
     *      handler must have been registered using {@link #reRegisterActionHandler(String, android.content.Context)})</li>
     *     <li>BEGIN action: [action:]* END ; e.g. BEGIN ALERT "DoorSmashed": GOTO "DoorBroken": END</li>
     * </ul>
     * Please note that the items in quotes must not contain
     * whitespace of colons. For more information on action
     * statements, please see the user manual.
     * <p>
     * The <code>eventName</code> must be unique within the state.
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and be initialised ({@link #reInitialise(android.content.Context)}).
     * <p>
     * All handles must be valid, either by using their <code>load()</code>
     * method, or by using them after mutation by another
     * Rules engine method.
     *
     * @param eventName the name of the event of the rule, must contain no whitespace
     * @param actionStatement defines the action(s) to be performed if the event is triggered
     * @param stateHandle a handle referring to the state that the event is to be added to
     * @param stateMachineHandle a handle referring to the state machine that the state is in
     * @param context of your application
     * @return the result of the rule creation, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reAddRule(String eventName, String actionStatement, StateHandle stateHandle, StateMachineHandle stateMachineHandle, Context context) {
        if (!running&&initialised) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.insertRule(eventName,actionStatement,stateHandle,stateMachineHandle);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Method for adding custom action handlers to the list
     * of built in ones.
     * <p>
     * These custom action handlers are similar to the alert
     * actions, in that they have a value in quotes that is
     * passed to the action handler.
     * <p>
     * When a custom action is triggered {@link ReEvent#reRaiseCustomAction(String, String)}
     * is called by the Rules Engine.
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and be initialised ({@link #reInitialise(android.content.Context)}).
     *
     * @param actionName the name of the action to be registered,
     *                   must be unique
     * @param context of your application
     * @return the result of the action handler registration, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reRegisterActionHandler(String actionName, Context context) {
        if (!running&&initialised) {
            dataSource = new DataSource();
            dataSource.open(context);
            Status result = dataSource.registerActionHandler(actionName);
            dataSource.close();
            return result;
        }  else if (initialised){
            Log.i(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Method for creating state machines using a script file
     * at the location specified.
     * <p>
     * The script file at the location specified must contain
     * a valid script. A valid script is as follows:
     * <code>
     *  #this is a comment
     *  TITLE “ScriptTitle”
     *  VERSION “ScriptVersion”
     *      [MACHINE “StateMachineName”
     *          [STATE “StateName”
     *              [ON “EventName” actionStatement ]*
     *          ]*
     *      ]*
     * </code>
     * <p>
     * For example, this is a valid script:
     * <code>
     *  #By Oliver Black
     *  TITLE “Super state machines”
     *  VERSION “1.1.2 RC”
     *      MACHINE “Doorbell”
     *          STATE “Idle”
     *              ON “Ring” BEGIN
     *                  GOTO “Ringing” :
     *                  ALERT “Bell rung” :
     *          STATE “Ringing”
     *              ON “Enter” TIMEOUT 10
     *              ON “Timeout” GOTO “Idle”
     *      MACHINE “Door”
     *          STATE “Open”
     *             ON “Closed” GOTO “Closed”
     *          STATE “Closed”
     *              ON “Opened” GOTO “Open”
     * </code>
     * You can use custom action handlers, as long as they have been
     * registered (using {@link #reRegisterActionHandler(String, android.content.Context)})
     * before you call this.
     * For more information on scripts, please see the user
     * manual.
     * <p>
     * The <code>fileName</code> supplied must refer to a file
     * accessible by the following method:
     * <code>
     * File scriptFile = new File(context.getFilesDir(),fileName);
     * </code>
     * This means that the context you supply must be
     * the same as the one used to generate the file
     * location.
     * <p>
     * As the script decoder is quite basic, it doesn't return
     * complex log statements or error codes.
     * <p>
     * Reading a new script file does not delete any pre-existing
     * state machines, it merely adds to them, if you wish to delete them
     * you should call {@link #reInitialise(android.content.Context)} before
     * calling this.
     * <p>
     * The Rules Engine must not be running ({@link #reStop(android.content.Context)}),
     * and be initialised ({@link #reInitialise(android.content.Context)}).
     *
     * @param fileName location of the script file
     * @param context of your application
     * @return the result of the script reading, <code>RE_STATUS_OK</code> on success, and an
     * appropriate status on failure ({@link Status})
     */
    public Status reAcceptScript(String fileName, Context context) {
        if (!running&&initialised) {
            ScriptDecoder scriptDecoder = new ScriptDecoder(fileName,context);
            Status result = scriptDecoder.decode();
            scriptTitle=scriptDecoder.scriptTitle;
            scriptVersion=scriptDecoder.scriptVersion;
            return result;
        }  else if (initialised){
            Log.i(Constants.RE_TAG,"Rules Engine is running");
            return Status.RE_STATUS_IS_RUNNING;
        } else {
            Log.e(Constants.RE_TAG,"Rules Engine isn't initialised");
            return Status.RE_STATUS_NOT_INITIALISED;
        }
    }

    /**
     * Method to get the contents of the title tag of the last
     * script file read.
     * @return the title of the script file, or null if none have
     * been read
     */
    public String reGetScriptTitle(){
        return scriptTitle;
    }

    /**
     * Method to get the contents of the version tag of the
     * last script file read.
     * @return the version of the script file, or null if none have
     * been read
     */
    public String reGetScriptVersion(){
        return scriptVersion;
    }
}
