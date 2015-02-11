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
import com.ollieapps.rulesengine.rulesengine.ReEvent;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;

import java.io.FileOutputStream;


public class MainActivity extends Activity {

    private static final String DEBUG_TAG = "TestActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Button testFunctionCreation = (Button) findViewById(R.id.testFunction);
        Button testScriptCreation = (Button) findViewById(R.id.testScript);
        Button testEventHandling = (Button) findViewById(R.id.testEventRaising);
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
        testEventHandling.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testEventHandlingMethod();
            }
        });
    }

    private void testEventHandlingMethod() {
        Context context = getApplicationContext();
        ReEvent reEvent = new ReEvent(context);
        reEvent.reRaiseEvent("PIR",DEBUG_TAG,context);
        
    }

    private void testFunctionCreationMethod() {
        Context context = getApplicationContext();
        ReConfig reConfig = new ReConfig(context);
        reConfig.reStop(context);
        reConfig.reInitialise(context);
        reConfig.reRegisterActionHandler("YAWN",context);
        StateMachineHandle barryHandle = new StateMachineHandle();
        reConfig.reCreateStateMachine("barry",barryHandle,context);
        StateHandle asleepHandle = new StateHandle();
        reConfig.reAddState("asleep",barryHandle,asleepHandle,context);
        reConfig.reAddRule("well_rested","BEGIN GOTO \"awake\": ALERT \"BARRY_IS_UP\": END",asleepHandle,barryHandle,context);
        StateHandle awakeHandle = new StateHandle();
        reConfig.reAddState("awake",barryHandle,awakeHandle,context);
        reConfig.reAddRule("tired","BEGIN GOTO \"well_rested\": YAWN \"Loudly\": END",awakeHandle,barryHandle,context);
        reConfig.reSetInitialState(awakeHandle,barryHandle,context);
        reConfig.reStart(context);

    }

    private void testScriptCreationMethod() {
        String fileName = "TEST_FILE";
        String script = "  # Example state machine \n\n" +
                "TITLE \"Example\" VERSION \"1.0\" MACHINE \"SENSOR_MONITOR\" STATE \"Base\" ON \"PIR\" GOTO \"Elevated\" ON \"DOOR\" GOTO \"Trigger\" STATE \"Elevated\" ON \"ENTER\" TIMEOUT 10 ON \"TIMEOUT\" GOTO \"Base\" ON \"PIR\" GOTO \"Trigger\" ON \"DOOR\" GOTO \"Trigger\" STATE \"Trigger\" ON \"ENTER\" BEGIN ALERT \"Room Sensors\": SOUND \"BELL\": GOTO \"Base\": END";
        FileOutputStream outputStream;
        try {
            outputStream = openFileOutput(fileName, Context.MODE_PRIVATE);
            outputStream.write(script.getBytes());
            outputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Context context = getApplicationContext();
        ReConfig reConfig = new ReConfig(context);
        reConfig.reStop(context);
        reConfig.reInitialise(context);
        reConfig.reRegisterActionHandler("SOUND",context);
        reConfig.reAcceptScript(fileName,context);
        reConfig.reStart(context);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
}
