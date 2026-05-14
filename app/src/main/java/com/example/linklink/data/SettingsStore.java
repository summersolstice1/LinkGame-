package com.example.linklink.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.linklink.game.Difficulty;

public class SettingsStore {
    private static final String PREFS = "link_settings";
    private static final String KEY_DIFFICULTY = "default_difficulty";
    private static final String KEY_BGM = "background_music";
    private static final String KEY_SOUND = "sound_effects";
    private static final String KEY_USER = "user_name";
    private static final String KEY_VERSION_PROMPT = "version_prompt_seen";

    private final SharedPreferences prefs;

    public SettingsStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public Difficulty getDefaultDifficulty() {
        return Difficulty.fromName(prefs.getString(KEY_DIFFICULTY, Difficulty.MEDIUM.name()));
    }

    public void setDefaultDifficulty(Difficulty difficulty) {
        prefs.edit().putString(KEY_DIFFICULTY, difficulty.name()).apply();
    }

    public boolean isBackgroundMusicEnabled() {
        return prefs.getBoolean(KEY_BGM, true);
    }

    public void setBackgroundMusicEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_BGM, enabled).apply();
    }

    public boolean isSoundEffectsEnabled() {
        return prefs.getBoolean(KEY_SOUND, true);
    }

    public void setSoundEffectsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_USER, "Player");
    }

    public void setUserName(String userName) {
        String value = userName == null || userName.trim().isEmpty() ? "Player" : userName.trim();
        prefs.edit().putString(KEY_USER, value).apply();
    }

    public boolean hasSeenVersionPrompt() {
        return prefs.getBoolean(KEY_VERSION_PROMPT, false);
    }

    public void markVersionPromptSeen() {
        prefs.edit().putBoolean(KEY_VERSION_PROMPT, true).apply();
    }
}
