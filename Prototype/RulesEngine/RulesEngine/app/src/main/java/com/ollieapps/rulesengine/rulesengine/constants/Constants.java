package com.ollieapps.rulesengine.rulesengine.constants;

/**
 * @author Oliver Black
 *
 * Constants used by the Rules Engine
 */
public class Constants {
    /**
     * Log statements referring explicitly to SQL transactions use this tag
     */
    public static final String DB_TAG="ReDatabase";

    /**
     * Log statements referring to Rules Engine operations use this tag
     */
    public static final String RE_TAG="RulesEngine";

    /**
     * Log statements from handles use this tag
     */
    public static final String HANDLE_TAG= "RulesEngineHandles";

    /**
     * Built in action handler
     */
    public static final String EVENT = "EVENT";

    /**
     * Built in action handler
     */
    public static final String TIMEOUT = "TIMEOUT";

    /**
     * Built in action handler
     */
    public static final String GOTO = "GOTO";

    /**
     * Built in action handler
     */
    public static final String ALERT = "ALERT";

    /**
     * Built in action handler
     */
    public static final String ENTER = "ENTER";

    /**
     * Key used by the Rules Engine to save its current status in shared preferences
     */
    public static final String SHARED_PREFERENCES_KEY = "Rhenium";

    /**
     * Shared preferences field name
     */
    public static final String INITIALISED = "initialised";

    /**
     * Shared preferences field name
     */
    public static final String RUNNING = "running";

    /**
     * Shared preferences field name
     */
    public static final String SCRIPT_TITLE = "scriptTitle";

    /**
     * Shared preferences field name
     */
    public static final String SCRIPT_VERSION = "scriptVersion";

    /**
     * Log statements referring explicitly to file I/O use this tag
     */
    public static final String FILEREADER_TAG = "RulesEngineScriptReader";
}
