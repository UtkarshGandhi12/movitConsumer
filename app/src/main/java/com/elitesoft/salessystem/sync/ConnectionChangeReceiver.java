package com.elitesoft.salessystem.sync;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.Toast;

import com.elitesoft.salessystem.common.Constants;
import com.elitesoft.salessystem.utils.Utils;


public class ConnectionChangeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String status = Utils.INSTANCE.getConnectivityStatusString(context);
        Toast.makeText(context,status, Toast.LENGTH_LONG).show();
        if(!status.equals(Constants.NO_CONNECTION)){
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(new Intent(context, SyncData.class));
            } else {
                context.startService(new Intent(context, SyncData.class));
            }
        }
    }
}
