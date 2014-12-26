package com.ollieapps.rulesengine.rulesengine.libraries;

import android.content.Context;

import com.ollieapps.rulesengine.rulesengine.enumerations.Status;

/**
 * Created by Oliver on 23/12/2014.
 */
public class ScriptDecoder {
    private final Context context;
    private final String fileName;

    public ScriptDecoder(String fileName, Context context) {
        this.fileName = fileName;
        this.context = context;
    }

    public Status decode() {
        //todo actually implement
        return Status.RE_STATUS_OK;
    }
}
