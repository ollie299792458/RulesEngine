package com.ollieapps.rulesengine.rulesengine.internal;

/**
 * Created by Oliver on 10/10/2014.
 */
public class StateMachine {
    private String name;
    private String currentState;
    private String initialState;

    public String getInitialState() {
        return initialState;
    }

    public void setInitialState(String initialState) {
        this.initialState = initialState;
    }

    public String getCurrentState() {
        return currentState;
    }

    public String getName() {
        return name;
    }

    public void setCurrentState(String currentState) {
        this.currentState = currentState;
    }

    public void setName(String name) {
        this.name = name;
    }

    public StateMachine(String stateMachineName, String currentState, String initialState){
        setName(stateMachineName);
        setCurrentState(currentState);
        setInitialState(initialState);
    }
}
