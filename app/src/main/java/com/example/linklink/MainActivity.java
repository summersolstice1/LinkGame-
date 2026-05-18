package com.example.linklink;

import android.Manifest;
import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentTransaction;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.linklink.data.SettingsStore;
import com.example.linklink.game.Difficulty;
import com.example.linklink.media.MusicService;
import com.example.linklink.ui.FooterView;
import com.example.linklink.ui.GameFragment;
import com.example.linklink.ui.HelpFragment;
import com.example.linklink.ui.RankingFragment;
import com.example.linklink.ui.SettingsFragment;

public class MainActivity extends Activity {
    public static final String ACTION_GAME_FINISHED = "com.example.linklink.ACTION_GAME_FINISHED";
    public static final String ACTION_GAME_FAILED = "com.example.linklink.ACTION_GAME_FAILED";
    public static final String EXTRA_SECONDS = "extra_seconds";
    public static final String EXTRA_MOVES = "extra_moves";
    public static final String EXTRA_RANK = "extra_rank";
    public static final String EXTRA_DIFFICULTY = "extra_difficulty";
    public static final String EXTRA_SCORE = "extra_score";
    public static final String EXTRA_REMAINING_PAIRS = "extra_remaining_pairs";
    public static final String EXTRA_CLEARED_PAIRS = "extra_cleared_pairs";
    public static final String EXTRA_RESULT_REASON = "extra_result_reason";

    private static final String CHANNEL_TIME = "play_time";
    private static final int NOTIFICATION_TIME = 1201;
    private static final int REQUEST_NOTIFICATIONS = 33;
    private static final int CURRENT_DATA_VERSION = 1;
    private static final int REQUIRED_DATA_VERSION = 2;

    private static final int MENU_NEW_GAME = 1;
    private static final int MENU_SETTINGS = 2;
    private static final int MENU_MUSIC = 3;
    private static final int MENU_VERSION_CHECK = 4;
    private static final int MENU_EASY = 11;
    private static final int MENU_MEDIUM = 12;
    private static final int MENU_HARD = 13;

    private int containerId;
    private SettingsStore settings;
    private Difficulty currentDifficulty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settings = new SettingsStore(this);
        currentDifficulty = settings.getDefaultDifficulty();
        createNotificationChannel();
        ensureNotificationPermission();
        setTitle("连连看独立版");
        setContentView(createRoot());
        showFragment("game");
        checkVersionWithIntent();
    }

    @Override
    protected void onStart() {
        super.onStart();
        applyMusicPreference();
    }

    @Override
    protected void onStop() {
        stopService(new Intent(this, MusicService.class));
        super.onStop();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, MENU_NEW_GAME, 0, "新游戏");
        SubMenu difficulty = menu.addSubMenu("难度");
        difficulty.add(100, MENU_EASY, 0, "简单（10种图标）").setCheckable(true);
        difficulty.add(100, MENU_MEDIUM, 1, "中等（15种图标）").setCheckable(true);
        difficulty.add(100, MENU_HARD, 2, "困难（25种图标）").setCheckable(true);
        difficulty.setGroupCheckable(100, true, true);
        menu.add(0, MENU_MUSIC, 2, "背景音乐开关");
        menu.add(0, MENU_SETTINGS, 3, "参数设置");
        menu.add(0, MENU_VERSION_CHECK, 4, "版本检查");
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        menu.findItem(MENU_EASY).setChecked(currentDifficulty == Difficulty.EASY);
        menu.findItem(MENU_MEDIUM).setChecked(currentDifficulty == Difficulty.MEDIUM);
        menu.findItem(MENU_HARD).setChecked(currentDifficulty == Difficulty.HARD);
        menu.findItem(MENU_MUSIC).setTitle(settings.isBackgroundMusicEnabled() ? "关闭背景音乐" : "开启背景音乐");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == MENU_NEW_GAME) {
            startNewGame();
            return true;
        }
        if (item.getItemId() == MENU_SETTINGS) {
            showFragment("settings");
            return true;
        }
        if (item.getItemId() == MENU_MUSIC) {
            settings.setBackgroundMusicEnabled(!settings.isBackgroundMusicEnabled());
            applyMusicPreference();
            invalidateOptionsMenu();
            return true;
        }
        if (item.getItemId() == MENU_VERSION_CHECK) {
            openVersionCheckPage();
            return true;
        }
        Difficulty difficulty = null;
        if (item.getItemId() == MENU_EASY) {
            difficulty = Difficulty.EASY;
        } else if (item.getItemId() == MENU_MEDIUM) {
            difficulty = Difficulty.MEDIUM;
        } else if (item.getItemId() == MENU_HARD) {
            difficulty = Difficulty.HARD;
        }
        if (difficulty != null) {
            setCurrentDifficulty(difficulty, true);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public Difficulty getCurrentDifficulty() {
        return currentDifficulty;
    }

    public void setCurrentDifficulty(Difficulty difficulty, boolean restartGame) {
        currentDifficulty = difficulty;
        settings.setDefaultDifficulty(difficulty);
        invalidateOptionsMenu();
        if (restartGame) {
            showFragment("game");
            Fragment fragment = getFragmentManager().findFragmentByTag("game");
            if (fragment instanceof GameFragment) {
                ((GameFragment) fragment).startNewGame(difficulty);
            }
        }
        Toast.makeText(this, "当前难度：" + difficulty.getLabel(), Toast.LENGTH_SHORT).show();
    }

    public void applyMusicPreference() {
        Intent intent = new Intent(this, MusicService.class);
        if (settings.isBackgroundMusicEnabled()) {
            startService(intent);
        } else {
            stopService(intent);
        }
    }

    public void showPlayTimeNotification(int seconds) {
        showGameNotification("游戏时间提醒", "已经连续游戏 " + seconds + " 秒，注意管控时间。", NOTIFICATION_TIME);
    }

    public void showTimeRunningOutNotification(int secondsLeft) {
        showGameNotification("倒计时提醒", "只剩 " + secondsLeft + " 秒，抓紧消除剩余动物。", NOTIFICATION_TIME + 1);
    }

    private void showGameNotification(String title, String content, int notificationId) {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, content, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_TIME)
                : new Notification.Builder(this);
        Notification notification = builder
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(content)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build();
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        manager.notify(notificationId, notification);
    }

    private View createRoot() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(248, 250, 252));

        containerId = View.generateViewId();
        FrameLayout container = new FrameLayout(this);
        container.setId(containerId);
        root.addView(container, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));
        nav.setBackgroundColor(Color.rgb(15, 23, 42));
        nav.addView(navButton("游戏", "game"), navParams());
        nav.addView(navButton("说明", "help"), navParams());
        nav.addView(navButton("设置", "settings"), navParams());
        nav.addView(navButton("排行", "ranking"), navParams());
        root.addView(nav, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        root.addView(FooterView.create(this), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        return root;
    }

    private Button navButton(String text, String tag) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.TRANSPARENT);
        button.setOnClickListener(v -> showFragment(tag));
        return button;
    }

    private LinearLayout.LayoutParams navParams() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private void showFragment(String tag) {
        Fragment fragment;
        if ("help".equals(tag)) {
            fragment = new HelpFragment();
        } else if ("settings".equals(tag)) {
            fragment = new SettingsFragment();
        } else if ("ranking".equals(tag)) {
            fragment = new RankingFragment();
        } else {
            fragment = GameFragment.newInstance(currentDifficulty.name());
        }
        FragmentTransaction transaction = getFragmentManager().beginTransaction();
        transaction.replace(containerId, fragment, tag);
        transaction.commit();
        getFragmentManager().executePendingTransactions();
    }

    private void startNewGame() {
        showFragment("game");
        Fragment fragment = getFragmentManager().findFragmentByTag("game");
        if (fragment instanceof GameFragment) {
            ((GameFragment) fragment).startNewGame(currentDifficulty);
        }
    }

    private void checkVersionWithIntent() {
        if (CURRENT_DATA_VERSION < REQUIRED_DATA_VERSION && !settings.hasSeenVersionPrompt()) {
            settings.markVersionPromptSeen();
            Intent intent = new Intent(this, UpgradeActivity.class);
            intent.putExtra("current", CURRENT_DATA_VERSION);
            intent.putExtra("required", REQUIRED_DATA_VERSION);
            startActivity(intent);
        }
    }

    private void openVersionCheckPage() {
        Intent intent = new Intent(this, UpgradeActivity.class);
        intent.putExtra("current", CURRENT_DATA_VERSION);
        intent.putExtra("required", REQUIRED_DATA_VERSION);
        startActivity(intent);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT < 26) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_TIME,
                "游戏时间提醒",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription("用户连续游戏超过2分钟时提醒");
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        manager.createNotificationChannel(channel);
    }

    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
