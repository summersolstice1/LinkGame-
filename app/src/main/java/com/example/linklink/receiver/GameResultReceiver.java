package com.example.linklink.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.linklink.CelebrationActivity;
import com.example.linklink.MainActivity;

public class GameResultReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!MainActivity.ACTION_GAME_FINISHED.equals(intent.getAction())) {
            return;
        }
        Intent celebration = new Intent(context, CelebrationActivity.class);
        celebration.putExtras(intent);
        celebration.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(celebration);
    }
}
