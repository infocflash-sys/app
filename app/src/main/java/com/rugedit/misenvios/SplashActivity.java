package com.rugedit.misenvios;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SplashActivity que reproduce un video introductorio antes de pasar a la pantalla de login
 * Implementa diseño edge-to-edge para una experiencia visual moderna
 */
public class SplashActivity extends AppCompatActivity {
    private static final int VIDEO_TIMEOUT = 4000; // Tiempo máximo para esperar el video

    private VideoView videoView;
    private ProgressBar loadingIndicator;
    private Handler handler;
    private static final int SPLASH_DELAY = 500; // Delay adicional después del video

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar edge-to-edge moderno para splash (sin FLAG_FULLSCREEN obsoleto)
        EdgeToEdgeHelper.setupEdgeToEdgeForSplash(this);
        
        setContentView(R.layout.activity_splash);
        
        initializeViews();
        setupVideo();
    }

    private void initializeViews() {
        videoView = findViewById(R.id.video_view);
        loadingIndicator = findViewById(R.id.loading_indicator);
        handler = new Handler(Looper.getMainLooper());
    }

    private void setupVideo() {
        loadingIndicator.setVisibility(View.VISIBLE);

        String videoPath = "android.resource://" + getPackageName() + "/" + R.raw.intro;
        videoView.setVideoURI(Uri.parse(videoPath));

        // Timeout de respaldo por si el video no responde
        handler.postDelayed(() -> {
            if (!videoView.isPlaying()) {
                Log.e("SplashActivity", "Timeout: el video no inició a tiempo");
                navigateToLogin();
            }
        }, VIDEO_TIMEOUT);

        videoView.setOnPreparedListener(mp -> {
            handler.removeCallbacksAndMessages(null); // Cancelar timeout si se prepara bien
            loadingIndicator.setVisibility(View.GONE);
            mp.setLooping(false);
            mp.start();
        });

        videoView.setOnCompletionListener(mp -> navigateToLogin());

        videoView.setOnErrorListener((mp, what, extra) -> {
            Log.e("SplashActivity", "Error al reproducir video: " + what + ", extra: " + extra);
            handler.removeCallbacksAndMessages(null);
            loadingIndicator.setVisibility(View.VISIBLE);
            handler.postDelayed(this::navigateToLogin, SPLASH_DELAY);
            return true;
        });
    }


    private void navigateToLogin() {
        // Crear intent para ir a la pantalla de login
        Intent loginIntent = new Intent(SplashActivity.this, LoginActivity.class);
        startActivity(loginIntent);
        
        // Finalizar esta actividad para evitar que el usuario regrese
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Pausar el video si la actividad se pausa
        if (videoView != null && videoView.isPlaying()) {
            videoView.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reanudar el video si estaba pausado
        if (videoView != null && !videoView.isPlaying()) {
            videoView.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Limpiar recursos
        if (videoView != null) {
            videoView.stopPlayback();
        }
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }
}
