package com.ollieapps.rulesengine.rulesengine.internal;

/**
 * Created by Oliver on 13/10/2014.
 */
public class Rule {
    private int ruleId;
    private String eventName;
    private String stateName;

    public String getEventName() {
        return eventName;
    }

    public int getRuleId() {
        return ruleId;
    }

    public String getStateName() {
        return stateName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public void setRuleId(int ruleId) {
        this.ruleId = ruleId;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }
}
