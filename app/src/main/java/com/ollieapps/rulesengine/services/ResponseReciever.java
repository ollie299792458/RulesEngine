package com.ollieapps.rulesengine.services;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.support.v4.app.NotificationCompat;

import com.ollieapps.rulesengine.Constants;
import com.ollieapps.rulesengine.R;
import com.ollieapps.rulesengine.ui.MainActivity;

public class ResponseReciever extends BroadcastReceiver {

    public ResponseReciever() {
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction()==Constants.BROADCAST_ACTION){
            NotificationCompat.Builder notiBuilder =
                    new NotificationCompat.Builder(context)
                            .setSmallIcon(R.drawable.ic_launcher)
                            .setContentTitle("Testin 1,2,3")
                            .setContentText(intent.getStringExtra(Constants.RETURN_STRING));
            Intent resultIntent = new Intent(context, MainActivity.class);
            PendingIntent resultPendingIntent =
                    PendingIntent.getActivity(context,1,intent,PendingIntent.FLAG_UPDATE_CURRENT);
            notiBuilder.setContentIntent(resultPendingIntent);

            int mNotificationId = 001;
// Gets an instance of the NotificationManager service
            NotificationManager mNotifyMgr =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
// Builds the notification and issues it.
            mNotifyMgr.notify(mNotificationId, notiBuilder.build());

        }
    }

}
