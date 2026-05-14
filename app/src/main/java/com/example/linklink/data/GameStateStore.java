package com.example.linklink.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.linklink.game.Difficulty;
import com.example.linklink.game.GameBoard;

public class GameStateStore {
    private static final String PREFS = "link_saved_game";
    private static final String KEY_HAS_GAME = "has_game";
    private static final String KEY_BOARD = "board";
    private static final String KEY_DIFFICULTY = "difficulty";
    private static final String KEY_SECONDS = "seconds";
    private static final String KEY_REMAINING_SECONDS = "remaining_seconds";
    private static final String KEY_TIME_LIMIT_SECONDS = "time_limit_seconds";
    private static final String KEY_MOVES = "moves";
    private static final String KEY_MATCHES = "matches";

    private final SharedPreferences prefs;

    public GameStateStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void save(GameBoard board, Difficulty difficulty, int seconds, int remainingSeconds,
                     int timeLimitSeconds, int moves, int matches) {
        if (board == null || board.isComplete()) {
            clear();
            return;
        }
        prefs.edit()
                .putBoolean(KEY_HAS_GAME, true)
                .putString(KEY_BOARD, board.encode())
                .putString(KEY_DIFFICULTY, difficulty.name())
                .putInt(KEY_SECONDS, seconds)
                .putInt(KEY_REMAINING_SECONDS, remainingSeconds)
                .putInt(KEY_TIME_LIMIT_SECONDS, timeLimitSeconds)
                .putInt(KEY_MOVES, moves)
                .putInt(KEY_MATCHES, matches)
                .apply();
    }

    public SavedGame load() {
        if (!prefs.getBoolean(KEY_HAS_GAME, false)) {
            return null;
        }
        GameBoard board = GameBoard.fromEncoded(prefs.getString(KEY_BOARD, ""));
        Difficulty difficulty = Difficulty.fromName(prefs.getString(KEY_DIFFICULTY, Difficulty.MEDIUM.name()));
        int timeLimitSeconds = prefs.getInt(KEY_TIME_LIMIT_SECONDS, difficulty.getTimeLimitSeconds());
        int elapsedSeconds = prefs.getInt(KEY_SECONDS, 0);
        int remainingSeconds = prefs.getInt(
                KEY_REMAINING_SECONDS,
                Math.max(0, timeLimitSeconds - elapsedSeconds)
        );
        return new SavedGame(
                board,
                difficulty,
                elapsedSeconds,
                remainingSeconds,
                timeLimitSeconds,
                prefs.getInt(KEY_MOVES, 0),
                prefs.getInt(KEY_MATCHES, 0)
        );
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    public static class SavedGame {
        public final GameBoard board;
        public final Difficulty difficulty;
        public final int seconds;
        public final int remainingSeconds;
        public final int timeLimitSeconds;
        public final int moves;
        public final int matches;

        SavedGame(GameBoard board, Difficulty difficulty, int seconds, int remainingSeconds,
                  int timeLimitSeconds, int moves, int matches) {
            this.board = board;
            this.difficulty = difficulty;
            this.seconds = seconds;
            this.remainingSeconds = remainingSeconds;
            this.timeLimitSeconds = timeLimitSeconds;
            this.moves = moves;
            this.matches = matches;
        }
    }
}
