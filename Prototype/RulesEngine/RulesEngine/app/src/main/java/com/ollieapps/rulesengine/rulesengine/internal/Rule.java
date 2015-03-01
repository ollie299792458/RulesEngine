package com.ollieapps.rulesengine.rulesengine.internal;

/**
 * @author Oliver Black
 *
 * Internal class used to represent entries in the rule table as objects.
 */
public class Rule {
    private long ruleId;
    private String eventName;
    private long stateId;

    public String getEventName() {
        return eventName;
    }

    public long getRuleId() {
        return ruleId;
    }

    public long getStateId() {
        return stateId;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName.trim().toLowerCase();
    }

    public void setRuleId(long ruleId) {
        this.ruleId = ruleId;
    }

    public void setStateId(long stateId) {
        this.stateId = stateId;
    }
}
