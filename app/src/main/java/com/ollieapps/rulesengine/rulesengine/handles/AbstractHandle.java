package com.ollieapps.rulesengine.rulesengine.handles;

import com.ollieapps.rulesengine.rulesengine.enumerations.Status;
import com.ollieapps.rulesengine.rulesengine.internal.State;

/**
 * Created by Oliver on 05/11/2014.
 */
public class AbstractHandle {
    private Object name;

    public void setHandle(Object name) {
        this.name = name;
    }

    public Object getHandle() {
        return this.name;
    }
}
