package com.ollieapps.rulesengine.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.ollieapps.rulesengine.R;
import com.ollieapps.rulesengine.rulesengine.ReConfig;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;


public class MainActivity extends Activity {

    private ReConfig reConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Button initialise = (Button) findViewById(R.id.initialise);
        initialise.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reConfig= new ReConfig(getApplicationContext());
                reConfig.reInitialise(getApplicationContext());
            }
        });
        Button reInitialise = (Button) findViewById(R.id.reInitialise);
        reInitialise.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reConfig= new ReConfig(getApplicationContext());
                reConfig.reReinitialise(getApplicationContext());
            }
        });
        Button shutdown = (Button) findViewById(R.id.shutdown);
        shutdown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reConfig= new ReConfig(getApplicationContext());
                reConfig.reShutdown();
            }
        });
        Button start = (Button) findViewById(R.id.start);
        start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reConfig = new ReConfig(getApplicationContext());
                reConfig.reStart(getApplicationContext());
            }
        });
        Button stop = (Button) findViewById(R.id.stop);
        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reConfig=new ReConfig(getApplicationContext());
                reConfig.reStop(getApplicationContext());
            }
        });
        Button stateMachineCreate = (Button) findViewById(R.id.stateMachine);
        stateMachineCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StateMachineHandle stateMachineHandle = new StateMachineHandle();
                TextView stateMachineName = (TextView) findViewById(R.id.stateMacineName);

                reConfig= new ReConfig(getApplicationContext());
                reConfig.reCreateStateMachine(
                        (String) (stateMachineName.getText()),
                        stateMachineHandle,
                        getApplicationContext());

                TextView stateMachineKeyText = (TextView) findViewById(R.id.stateMachineKey);
                stateMachineKeyText.setText(stateMachineHandle.save());
            }
        });
        Button stateCreate = (Button) findViewById(R.id.state);
        stateCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StateMachineHandle stateMachineHandle = new StateMachineHandle();
                TextView stateMachineKey = (TextView) findViewById(R.id.stateMachineKey);
                stateMachineHandle.load((String) stateMachineKey.getText(),getApplicationContext());

                TextView stateName = (TextView) findViewById(R.id.state);
                StateHandle stateHandle = new StateHandle();

                reConfig= new ReConfig(getApplicationContext());
                reConfig.reAddState(
                        (String) stateName.getText(),
                        stateMachineHandle,
                        stateHandle,
                        getApplicationContext());
                TextView stateKeyText = (TextView) findViewById(R.id.stateKey);
                stateKeyText.setText(stateHandle.save());
            }
        });
        Button setInitialState = (Button) findViewById(R.id.initialState);
        setInitialState.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StateMachineHandle stateMachineHandle = new StateMachineHandle();
                TextView stateMachineKey = (TextView) findViewById(R.id.stateMachineKey);
                stateMachineHandle.load((String) stateMachineKey.getText(),getApplicationContext());

                StateHandle stateHandle = new StateHandle();
                TextView stateKey = (TextView) findViewById(R.id.stateKey);
                stateHandle.load((String) stateKey.getText(),getApplicationContext());

                reConfig = new ReConfig(getApplicationContext());
                reConfig.reSetInitialState(stateHandle,
                        stateMachineHandle,
                        getApplicationContext());
            }
        });
        Button addRule = (Button) findViewById(R.id.rule);
        addRule.findViewById()
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
}
