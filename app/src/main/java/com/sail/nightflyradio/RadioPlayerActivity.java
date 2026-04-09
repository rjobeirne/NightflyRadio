package com.sail.nightflyradio;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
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
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory;
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;

import java.util.concurrent.TimeUnit;

import wseemann.media.FFmpegMediaMetadataRetriever;

public class RadioPlayerActivity extends AppCompatActivity {

    private static final String TAG = "RadioPlayerActivity";
    public ExoPlayer player;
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
    private Handler metadataHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.radio_control);

        WifiManager wMgr = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        wifiLock = wMgr.createWifiLock(WifiManager.WIFI_MODE_FULL, "MyWifiLock");
        
        metadataHandler = new Handler(Looper.getMainLooper());

        urlMel = "https://mediaserviceslive.akamaized.net/hls/live/2038300/localmelbourne/index.m3u8";
        urlRN =  "https://mediaserviceslive.akamaized.net/hls/live/2038327/rnvic/index.m3u8";
        urlNews ="http://live-radio01.mediahubaustralia.com/PBW/mp3";
        urlRRR = "http://realtime.rrr.org.au/p13";
        urlPBS = "https://playerservices.streamtheworld.com/api/livestream-redirect/3PBS_FMAAC.m3u8";

        urlMusic = Environment.getExternalStorageDirectory().toString() + "/Music/music.mp3";

        // Create a bandwidth meter to adapt to network conditions
        DefaultBandwidthMeter bandwidthMeter = new DefaultBandwidthMeter.Builder(this).build();

        player = new ExoPlayer.Builder(this)
            .setMediaSourceFactory(
                new DefaultMediaSourceFactory(this)
                    .setLiveTargetOffsetMs(15000)  // Increased from 5000 to 15000ms for better HLS stability
                    .setLiveMaxPlaybackSpeed(1.02f))
            .setBandwidthMeter(bandwidthMeter)
            .build();

        // Add player listener for error handling
        player.addListener(new Player.Listener() {
            @Override
            public void onPlayerError(com.google.android.exoplayer2.PlaybackException error) {
                Log.e(TAG, "Player error: " + error.getErrorCodeName(), error);
                showErrorToast("Playback error: " + error.getErrorCodeName());
            }

            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_BUFFERING) {
                    Log.d(TAG, "Buffering...");
                } else if (playbackState == Player.STATE_READY) {
                    Log.d(TAG, "Ready to play");
                }
            }
        });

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
            @Override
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

    public void playRadio(String url) {
        wifiLock.acquire();
        flagWifiLock = true;
        if (!flagPlaying) {
            if (sleepFunction && !flagTimer) {
                SleepTimer();
                countDownTimer.start();
            }
            btnPlayStop.setBackgroundResource(R.drawable.outline_pause_circle_24);
            MediaItem mediaItem = new MediaItem.Builder()
                    .setUri(url)
                    .setLiveConfiguration(
                            new MediaItem.LiveConfiguration.Builder()
                                    .setMaxPlaybackSpeed(1.02f)
                                    .setMaxOffsetMs(15000)  // Increased for HLS stability
                                    .setMinOffsetMs(5000)   // Minimum offset to avoid underruns
                                    .build())
                    .build();
            player.setMediaItem(mediaItem);
            player.prepare();
            player.play();
            flagPlaying = true;
            flagTimer = true;
        }

        // Load metadata on background thread to avoid blocking UI
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    FFmpegMediaMetadataRetriever metaRetriever = new FFmpegMediaMetadataRetriever();
                    metaRetriever.setDataSource(url);
                    String icyMeta = metaRetriever.extractMetadata
                            (FFmpegMediaMetadataRetriever.METADATA_KEY_ICY_METADATA);
                    if (icyMeta != null) {
                        nameShow = icyMeta.substring(icyMeta.indexOf("='") + 2, icyMeta.indexOf("';"));
                    } else {
                        nameShow = null;
                    }
                    metaRetriever.release();
                    
                    // Update UI on main thread
                    metadataHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            mNowPlayingShowText.setText(nameShow);
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Error retrieving metadata: " + e.getMessage(), e);
                }
            }
        }).start();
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
                    , TimeUnit.SECONDS.toMinutes(timeRemain) -
                            TimeUnit.HOURS.toMinutes(TimeUnit.SECONDS.toHours(timeRemain))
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
        text.setTextColor(Color.parseColor("#FFFFFF"));
        toast.show();
    }

    private void showErrorToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        stopRadio();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
        }
    }
}