package com.lumora.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class PlayerActivity extends Activity {
    private ExoPlayer player;
    private PlayerView playerView;
    private String url, title;
    private android.content.SharedPreferences progress;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        url = getIntent().getStringExtra("url");
        title = getIntent().getStringExtra("title");
        progress = getSharedPreferences("lumora_progress", MODE_PRIVATE);

        FrameLayout root = new FrameLayout(this);
        playerView = new PlayerView(this);
        playerView.setUseController(true);
        root.addView(playerView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
        initializePlayer();
    }

    private String progressKey() { return Integer.toHexString(url.hashCode()); }

    private void initializePlayer() {
        if (url == null || !url.startsWith("https://")) {
            Toast.makeText(this, "Ссылка не поддерживается", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        player.setMediaItem(MediaItem.fromUri(url));
        long saved = progress.getLong(progressKey(), 0L);
        if (saved > 0) player.seekTo(saved);
        player.addListener(new Player.Listener() {
            @Override public void onPlayerError(PlaybackException error) {
                String message = "Не удалось воспроизвести видео. Проверьте ссылку, доступ и формат.";
                Toast.makeText(PlayerActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
        player.prepare();
        player.play();
    }

    @Override protected void onPause() {
        saveProgress();
        if (player != null) player.pause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        saveProgress();
        if (player != null) { player.release(); player = null; }
        super.onDestroy();
    }

    private void saveProgress() {
        if (player != null && url != null) {
            progress.edit().putLong(progressKey(), player.getCurrentPosition()).apply();
        }
    }
}
