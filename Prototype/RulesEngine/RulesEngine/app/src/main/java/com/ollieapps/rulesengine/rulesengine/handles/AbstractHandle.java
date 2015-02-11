package com.ollieapps.rulesengine.rulesengine.handles;

import com.ollieapps.rulesengine.rulesengine.enumerations.Status;
import com.ollieapps.rulesengine.rulesengine.internal.State;

/**
 * Created by Oliver on 05/11/2014.
 */
public class AbstractHandle {
    private Object handle;
    public static final String HANDLE_TAG= "RulesEngineHandles";

    public void setHandle(Object handle) {
        this.handle = handle;
    }

    public Object getHandle() {
        return this.handle;
    }

    public boolean isNull(){
        return this.handle == null;
    }
}
