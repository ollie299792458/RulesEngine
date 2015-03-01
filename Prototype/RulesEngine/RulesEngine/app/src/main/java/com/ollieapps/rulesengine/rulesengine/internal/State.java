package com.ollieapps.rulesengine.rulesengine.internal;

/**
 * @author Oliver Black
 *
 * Internal class used to represent entries in the state table as objects.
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
        this.name = name.trim().toLowerCase();
    }

    public void setStateMachineName(String stateMachineName) {
        this.stateMachineName = stateMachineName.trim().toLowerCase();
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
