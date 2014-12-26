package com.ollieapps.rulesengine.rulesengine.internal;

/**
 * Created by Oliver on 13/10/2014.
 */
public class State {
    private String name;
    private String stateMachineName;
    private long id;

    public String getName() {
        return name;
    }

    public String getStateMachineName() {
        return stateMachineName;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStateMachineName(String stateMachineName) {
        this.stateMachineName = stateMachineName;
    }

    public State(long id,String stateName, String stateMachineName){
        setId(id);
        setName(stateName);
        setStateMachineName(stateMachineName);
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
