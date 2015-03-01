package com.ollieapps.rulesengine.rulesengine.internal;

/**
 * @author Oliver Black
 *
 * Internal class used to represent entries in the action table as objects.
 */
public class Action {
    private long actionId;
    private String type;
    private String value;
    private String sourceName;
    private long ruleId;

    public Action(String type, String value, String sourceName){
        setType(type);
        setValue(value);
        setSourceName(sourceName);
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
        this.type = type.trim().toUpperCase();
    }

    public void setValue(String value) {
        this.value = value.trim().toLowerCase();
    }
}
