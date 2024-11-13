package com.sail.nightflyradio;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;

import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory;


import java.util.concurrent.TimeUnit;

import wseemann.media.FFmpegMediaMetadataRetriever;

public class RadioPlayerActivity extends AppCompatActivity {

//    public ExoPlayer player;
    private String url, urlMel, urlRN, urlNews, urlRRR, urlPBS, urlMusic;
    Boolean flagPlaying = false;
    Boolean flagWifiLock = false;
    Boolean flagTimer = false;
    int sleepTimer = 45;  // minutes
    TextView mNowPlayingShowText;
    TextView mClockTextView;
    TextView resetClock;
    ImageButton settingsButton;
    String nameShow;
    Boolean sleepFunction;
    ToggleButton btnPlayStop;
    long timeRemain;
    CountDownTimer countDownTimer;
    WifiManager.WifiLock wifiLock;

    private RadioPlayerService player;
    boolean serviceBound = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.radio_control);

        WifiManager wMgr = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        wifiLock = wMgr.createWifiLock(WifiManager.WIFI_MODE_FULL, "MyWifiLock");

        urlMel = "http://live-radio01.mediahubaustralia.com/3LRW/mp3";
        urlRN = "http://live-radio01.mediahubaustralia.com/2RNW/mp3";
        urlNews ="http://live-radio01.mediahubaustralia.com/PBW/mp3";
        urlRRR = "http://realtime.rrr.org.au/p13";
        urlPBS = "https://playerservices.streamtheworld.com/api/livestream-redirect/3PBS_FMAAC.m3u8";

        urlMusic = Environment.getExternalStorageDirectory().toString() + "/Music/music.mp3";

//        player = new ExoPlayer.Builder(this)
//        .setMediaSourceFactory(
//            new DefaultMediaSourceFactory(this).setLiveTargetOffsetMs(5000))
//                .build();

        View mNowPlayingLogo = findViewById(R.id.now_playing);
        TextView mNowPlayingText = findViewById(R.id.now_playing_text);
        mNowPlayingShowText = findViewById(R.id.now_playing_text_show);
        mClockTextView = findViewById(R.id.sleep_time);
        settingsButton = findViewById(R.id.button_settings);

        final ImageButton btnMel = findViewById(R.id.play_mel);
        final ImageButton btnRN = findViewById(R.id.play_rn);
        final ImageButton btnNews = findViewById(R.id.play_news);
        final ImageButton btnRRR = findViewById(R.id.play_rrr);
        final ImageButton btnPBS = findViewById(R.id.play_pbs);
        final ImageButton btnMusic = findViewById(R.id.play_music);
        btnPlayStop = findViewById(R.id.play_button);
        resetClock = findViewById(R.id.sleep_time);

        ImageButton turnOff = findViewById(R.id.stop_button);

        // Settings and preferences
        // Send Toast message on short click
        turnOff.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                shortClick("Long click to shutdown");
            }
        });
        turnOff.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                if (flagPlaying){
                    stopRadio();
                }
                finish();
                finishAffinity();
                System.exit(0);
                return false;
            }
        });

        // Settings and preferences
        // Send Toast message on short click
        settingsButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                shortClick("Long click to get to Settings");
            }
        });

        // Go to settings page on long click
        settingsButton.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                // opening a new intent to open settings activity.
                Intent i = new Intent(RadioPlayerActivity.this, SettingsActivity.class);
                startActivity(i);
                return false;
            }
        });

        btnPlayStop.setBackgroundResource(R.drawable.outline_play_circle_24);

        btnMel.setOnClickListener(new View.OnClickListener() {
            @Override  player = new ExoPlayer.Builder(this)
        .setMediaSourceFactory(
            new DefaultMediaSourceFactory(this).setLiveTargetOffsetMs(5000))
                .build();
            public void onClick(View v) {
                mNowPlayingLogo.setBackgroundResource(R.drawable.radio_melbourne);
                mNowPlayingText.setText("ABC Radio Melbourne");
                url = urlMel;
                stopRadio();
                playRadio(url);
            }
        });

        btnRN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mNowPlayingLogo.setBackgroundResource(R.drawable.radio_national);
                mNowPlayingText.setText("ABC Radio National");
                url = urlRN;
                stopRadio();
                playRadio(url);
            }
        });

        btnNews.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mNowPlayingLogo.setBackgroundResource(R.drawable.radio_news);
                mNowPlayingText.setText("ABC News Radio");
                url = urlNews;
                stopRadio();
                playRadio(url);
            }
        });

        btnRRR.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mNowPlayingLogo.setBackgroundResource(R.drawable.rrr);
                mNowPlayingText.setText("3RRR");
                url = urlRRR;
                stopRadio();
                playRadio(url);
            }
        });

        btnPBS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mNowPlayingLogo.setBackgroundResource(R.drawable.pbs);
                mNowPlayingText.setText("3PBS");
                url = urlPBS;
                stopRadio();
                playRadio(url);
            }
        });

        btnMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mNowPlayingLogo.setBackgroundResource(R.drawable.sleep);
                mNowPlayingText.setText("Music");
                url = urlMusic;
                stopRadio();
                playRadio(url);
            }
        });

        btnPlayStop.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (url != null) {
                    if (!flagPlaying) {
                        playRadio(url);
                        btnPlayStop.setBackgroundResource(R.drawable.outline_pause_circle_24);
                    } else {
                        stopRadio();
                        btnPlayStop.setBackgroundResource(R.drawable.outline_play_circle_24);
                    }
                }
            }
        });

         resetClock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                    ResetTimer();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Get settings from preferences
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        sleepFunction = sharedPreferences.getBoolean("prefs_sleep_function",Boolean.parseBoolean("TRUE"));
        sleepTimer = Integer.parseInt(sharedPreferences.getString("prefs_listen_time", "45"));
    }

    @SuppressLint("NewApi")
    public void playRadio(String url) {
        wifiLock.acquire();
        flagWifiLock = true;
        if (!flagPlaying) {
            if (sleepFunction && !flagTimer) {
                SleepTimer();
                countDownTimer.start();
            }
            btnPlayStop.setBackgroundResource(R.drawable.outline_pause_circle_24);

            Context context = getApplicationContext();
            Intent intent = new Intent(this, RadioPlayerService.class);
            intent.putExtra("url",url);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent);
            }
            

//            MediaItem mediaItem = new MediaItem.Builder()
//                    .setUri(url)
//                    .setLiveConfiguration(
//                            new MediaItem.LiveConfiguration.Builder()
//                                    .setMaxPlaybackSpeed(1.02f)
//                                    .build())
//                    .build();
//            player.setMediaItem(mediaItem);
//            player.prepare();
//            player.play();
            flagPlaying = true;
            flagTimer = true;
        }

            // load data file
            FFmpegMediaMetadataRetriever metaRetriever = new FFmpegMediaMetadataRetriever();
            metaRetriever.setDataSource(url);
            String icyMeta = metaRetriever.extractMetadata
                    (FFmpegMediaMetadataRetriever.METADATA_KEY_ICY_METADATA);
            if (icyMeta != null) {
                nameShow = icyMeta.substring(icyMeta.indexOf("='") + 2, icyMeta.indexOf("';"));
            } else {
                nameShow = null;
            }
        mNowPlayingShowText.setText(nameShow);
   }

    public void stopRadio() {
        if(player!=null && flagWifiLock){
            player.stop();
            wifiLock.release();
            flagPlaying = false;
            btnPlayStop.setBackgroundResource(R.drawable.outline_play_circle_24);
       }
    }

    public void showClock(long timeRemain) {
        if (sleepFunction) {
            String clockDisplay = String.format("%02d '"
//                            + " %02d\""
                    , TimeUnit.SECONDS.toMinutes(timeRemain) -
                            TimeUnit.HOURS.toMinutes(TimeUnit.SECONDS.toHours(timeRemain))
//                    , TimeUnit.SECONDS.toSeconds(timeRemain) -
//                            TimeUnit.MINUTES.toSeconds(TimeUnit.SECONDS.toMinutes(timeRemain))
            );

            if (flagPlaying) {
                mClockTextView.setText(clockDisplay);
            } else {
                mClockTextView.setText("");
            }
        } else {
            mClockTextView.setText("");
        }
    }

    public void SleepTimer() {
        countDownTimer = new CountDownTimer(sleepTimer * 60 * 1000, 1000) {
             public void onTick(long millisUntilFinished) {
                 timeRemain = (millisUntilFinished / 1000);
                 showClock(timeRemain);
             }
             public void onFinish() {
                 flagTimer = false;
                 player.setVolume((float) 0.8);
                 new Handler(Looper.myLooper()).postDelayed(new Runnable() {
                     @Override
                     public void run() {
                         player.setVolume((float) 0.6);
                         new Handler(Looper.myLooper()).postDelayed(new Runnable() {
                             @Override
                             public void run() {
                                player.setVolume((float) 0.4);
                                 new Handler(Looper.myLooper()).postDelayed(new Runnable() {
                                     @Override
                                     public void run() {
                                         player.setVolume((float) 0.2);
                                         new Handler(Looper.myLooper()).postDelayed(new Runnable() {
                                             @Override
                                             public void run() {
                                                 stopRadio();
                                                 player.setVolume((float) 1.0);
                                             }
                                         }, 3000);
                                     }
                                 }, 2000);
                             }
                         }, 2000);
                     }
                 }, 2000);
             }
         }.start();
    }

    public void ResetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer.start();
        }
    }

    public void shortClick(String message) {
        Toast toast = Toast.makeText(this, message, Toast.LENGTH_LONG);
        View view = toast.getView();
        TextView text = view.findViewById(android.R.id.message);
        /*Here you can do anything with above textview like text.setTextColor(Color.parseColor("#000000"));*/
        text.setTextColor(Color.parseColor("#FFFFFF"));
        toast.show();
    }

    @Override
    public void onBackPressed() {
        stopRadio();
        finish();
    }
}
