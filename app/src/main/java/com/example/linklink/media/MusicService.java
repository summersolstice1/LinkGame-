package com.example.linklink.media;

import android.app.Service;
import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.IBinder;

public class MusicService extends Service {
    private volatile boolean playing;
    private Thread worker;
    private AudioTrack audioTrack;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startToneLoop();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        stopToneLoop();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private synchronized void startToneLoop() {
        if (playing) {
            return;
        }
        playing = true;
        worker = new Thread(this::playLoop, "linklink-music");
        worker.start();
    }

    private synchronized void stopToneLoop() {
        playing = false;
        if (worker != null) {
            worker.interrupt();
            worker = null;
        }
        if (audioTrack != null) {
            try {
                audioTrack.stop();
            } catch (IllegalStateException ignored) {
            }
            audioTrack.release();
            audioTrack = null;
        }
    }

    private void playLoop() {
        try {
            int sampleRate = 22050;
            int minBuffer = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
            );
            int frameSizeBytes = 2;
            int fallbackBuffer = sampleRate;
            int bufferSize = minBuffer > 0 ? Math.max(minBuffer, fallbackBuffer) : fallbackBuffer;
            if (bufferSize % frameSizeBytes != 0) {
                bufferSize += frameSizeBytes - (bufferSize % frameSizeBytes);
            }
            audioTrack = new AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STREAM
            );
            short[] buffer = new short[bufferSize / frameSizeBytes];
            double phaseA = 0;
            double phaseB = 0;
            double incA = 2 * Math.PI * 261.63 / sampleRate;
            double incB = 2 * Math.PI * 329.63 / sampleRate;
            audioTrack.play();
            while (playing && !Thread.currentThread().isInterrupted()) {
                for (int i = 0; i < buffer.length; i++) {
                    double beat = 0.55 + 0.45 * Math.sin(phaseA / 64.0);
                    double sample = (Math.sin(phaseA) * 0.07 + Math.sin(phaseB) * 0.04) * beat;
                    buffer[i] = (short) (sample * Short.MAX_VALUE);
                    phaseA += incA;
                    phaseB += incB;
                    if (phaseA > Math.PI * 2) {
                        phaseA -= Math.PI * 2;
                    }
                    if (phaseB > Math.PI * 2) {
                        phaseB -= Math.PI * 2;
                    }
                }
                audioTrack.write(buffer, 0, buffer.length);
            }
        } catch (RuntimeException ignored) {
            playing = false;
        }
    }
}
