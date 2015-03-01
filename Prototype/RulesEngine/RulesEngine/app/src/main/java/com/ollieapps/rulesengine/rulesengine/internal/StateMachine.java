package com.ollieapps.rulesengine.rulesengine.internal;

/**
 * @author Oliver Black
 *
 * Internal class used to represent entries in the state machine table as objects.
 */
public class StateMachine {
    private String name;
    private long currentState;
    private long initialState;

    public long getInitialState() {
        return initialState;
    }

    public void setInitialState(long initialState) {
        this.initialState = initialState;
    }

    public long getCurrentState() {
        return currentState;
    }

    public String getName() {
        return name;
    }

    public void setCurrentState(long currentState) {
        this.currentState = currentState;
    }

    public void setName(String name) {
        this.name = name.trim().toLowerCase();
    }

    public StateMachine(String stateMachineName, long currentState, long initialState){
        setName(stateMachineName);
        setCurrentState(currentState);
        setInitialState(initialState);
    }
}
