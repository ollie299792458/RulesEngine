package com.ollieapps.rulesengine.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.ollieapps.rulesengine.Constants;
import com.ollieapps.rulesengine.R;
import com.ollieapps.rulesengine.rulesengine.ReConfig;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;
import com.ollieapps.rulesengine.rulesengine.internal.State;
import com.ollieapps.rulesengine.services.MainService;
import com.ollieapps.rulesengine.services.ResponseReciever;


public class MainActivity extends Activity {

    private ReConfig reConfig;
    private StateMachineHandle stmh;
    private StateHandle state1;
    private StateHandle state2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Intent startService = new Intent(this, MainService.class);
        startService.putExtra("Question", "What is your name");
        this.startService(startService);

        IntentFilter serviceIntentFilter = new IntentFilter(
                Constants.BROADCAST_ACTION);

        // Instantiates a new DownloadStateReceiver
        ResponseReciever serviceReciever =
                new ResponseReciever();
        // Registers the DownloadStateReceiver and its intent filters
        LocalBroadcastManager.getInstance(this).registerReceiver(
                serviceReciever,
                serviceIntentFilter);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void onExecuteClick(View view) {
    }
}
