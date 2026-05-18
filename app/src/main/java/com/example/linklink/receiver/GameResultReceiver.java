package com.example.linklink.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.linklink.CelebrationActivity;
import com.example.linklink.FailureActivity;
import com.example.linklink.MainActivity;

public class GameResultReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Intent resultActivity;
        if (MainActivity.ACTION_GAME_FINISHED.equals(intent.getAction())) {
            resultActivity = new Intent(context, CelebrationActivity.class);
        } else if (MainActivity.ACTION_GAME_FAILED.equals(intent.getAction())) {
            resultActivity = new Intent(context, FailureActivity.class);
        } else {
            return;
        }
        resultActivity.putExtras(intent);
        resultActivity.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(resultActivity);
    }
}
