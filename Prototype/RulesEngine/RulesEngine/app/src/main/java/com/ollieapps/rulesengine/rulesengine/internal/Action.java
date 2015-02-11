package com.ollieapps.rulesengine.rulesengine.internal;

/**
 * Created by Oliver on 13/10/2014.
 */
public class Action {
    private long actionId;
    private String type;
    private String value;
    private String sourceName;
    private long ruleId;

    public Action(String type, String value, String sourceName){
        this.type = type;
        this.value = value;
        this.sourceName = sourceName;
    }

    public long getRuleId() {
        return ruleId;
    }

    public long getActionId() {
        return actionId;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public void setRuleId(long ruleId) {
        this.ruleId = ruleId;
    }

    public void setActionId(long actionId) {
        this.actionId = actionId;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
