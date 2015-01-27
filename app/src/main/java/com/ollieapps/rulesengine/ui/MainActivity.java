package com.ollieapps.rulesengine.ui;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.ollieapps.rulesengine.R;
import com.ollieapps.rulesengine.rulesengine.ReConfig;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;


public class MainActivity extends Activity {

    private static final String DEBUG_TAG = "TestActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Button testFunctionCreation = (Button) findViewById(R.id.testFunction);
        Button testScriptCreation = (Button) findViewById(R.id.testScript);
        testFunctionCreation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testFunctionCreationMethod();
            }
        });
        testScriptCreation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testScriptCreationMethod();
            }
        });
    }

    private void testFunctionCreationMethod() {
        Context context = getApplicationContext();
        ReConfig reConfig = new ReConfig(context);
        reConfig.reInitialise(context);
        StateMachineHandle barryHandle = new StateMachineHandle();
        reConfig.reCreateStateMachine("barry",barryHandle,context);
        StateHandle asleepHandle = new StateHandle();
        reConfig.reAddState("asleep",barryHandle,asleepHandle,context);
        reConfig.reAddRule("well_rested","BEGIN GOTO \"awake\": ALERT \"BARRY_IS_UP\": END",asleepHandle,barryHandle,context);
        StateHandle awakeHandle = new StateHandle();
        reConfig.reAddState("awake",barryHandle,awakeHandle,context);
        reConfig.reAddRule("tired","GOTO \"well_rested\"",awakeHandle,barryHandle,context);
    }

    private void testScriptCreationMethod() {

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
}
