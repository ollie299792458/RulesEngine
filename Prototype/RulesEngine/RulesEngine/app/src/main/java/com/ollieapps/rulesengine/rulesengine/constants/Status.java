package com.ollieapps.rulesengine.rulesengine.constants;

/**
 * @author Oliver Black
 * @version 1.0.0
 *
 * Status is an enumeration used through out the Rules Engine to communicate results from the Rules
 * Engine to the user, and in some cases by the user to communicate with the Rules Engine.
 */
public enum Status {
    /**
     * Generic success status
     */
    RE_STATUS_OK,
    /**
     * The Rules Engine is running
     */
    RE_STATUS_IS_RUNNING,
    /**
     * The Rules Engine isn't running
     */
    RE_STATUS_NOT_RUNNING,
    /**
     * The name supplied already exists
     */
    RE_STATUS_NAME_NOT_UNIQUE,
    /**
     * The state machine handle supplied isn't valid
     */
    RE_STATUS_BAD_MACHINE_HANDLE,
    /**
     * The state handle supplied isn't valid
     */
    RE_STATUS_BAD_STATE_HANDLE,
    /**
     * The state required is missing
     */
    RE_STATUS_MISSING_STATE,
    /**
     * The event name contains whitespace
     */
    RE_STATUS_BAD_EVENT,
    /**
     * The even already exists
     */
    RE_STATUS_REPEATED_EVENT,
    /**
     * The action statement isn't valid
     */
    RE_STATUS_BAD_ACTION,
    /**
     * The value supplied is invalid
     */
    RE_STATUS_UNEXPECTED_PARAMETERS,
    /**
     * The file could not be read
     */
    RE_STATUS_FILE_READ_ERROR,
    /**
     * The script supplied contained an error
     */
    RE_STATUS_BAD_SCRIPT_COMMAND,
    /**
     * This key doesn't correspond to a state/state machine
     */
    RE_STATUS_BAD_KEY,
    /**
     * The rules engine isn't initialised
     */
    RE_STATUS_NOT_INITIALISED
}

