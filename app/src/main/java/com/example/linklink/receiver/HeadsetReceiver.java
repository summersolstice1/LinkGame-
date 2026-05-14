package com.example.linklink.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.widget.Toast;

import com.example.linklink.media.MusicService;

public class HeadsetReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) {
            context.stopService(new Intent(context, MusicService.class));
            Toast.makeText(context, "耳机拔出，背景音乐已关闭", Toast.LENGTH_SHORT).show();
        }
    }
}
