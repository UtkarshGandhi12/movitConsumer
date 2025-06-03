package com.elitesoft.salessystem.sync;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.elitesoft.salessystem.common.Constants;
import com.elitesoft.salessystem.utils.NetworkUtil;


public class BackgroundJobLower extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String status = NetworkUtil.getConnectivityStatusString(context);
        if (!status.equals(Constants.NO_CONNECTION)) {
            context.startService(new Intent(context, SyncData.class));
        }
    }
}
