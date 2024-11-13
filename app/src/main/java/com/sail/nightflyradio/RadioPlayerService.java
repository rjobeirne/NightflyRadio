package com.sail.nightflyradio;

import static android.content.Intent.getIntent;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import androidx.annotation.Nullable;

import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory;

public class RadioPlayerService extends Service {

    public String url;
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            url = intent.getStringExtra("url");
        } catch (NullPointerException e) {
            stopSelf();
        }
        startForeground(url);
        return super.onStartCommand(intent, flags, startId);
    }


    private void startForeground(String url) {

        ExoPlayer player = new ExoPlayer.Builder(this)
        .setMediaSourceFactory(
            new DefaultMediaSourceFactory(this).setLiveTargetOffsetMs(5000))
                .build();

            MediaItem mediaItem = new MediaItem.Builder()
                    .setUri(url)
                    .setLiveConfiguration(
                            new MediaItem.LiveConfiguration.Builder()
                                    .setMaxPlaybackSpeed(1.02f)
                                    .build())
                    .build();
            player.setMediaItem(mediaItem);
            player.prepare();
            player.play();

    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
