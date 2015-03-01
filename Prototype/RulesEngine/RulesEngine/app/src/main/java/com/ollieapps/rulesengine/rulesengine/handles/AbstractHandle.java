package com.ollieapps.rulesengine.rulesengine.handles;

/**
 * @author Oliver
 * @version 1.0.0
 *
 * This abstract class can be implemented to create a handle for an object
 */
public abstract class AbstractHandle {
    private Object handle;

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
