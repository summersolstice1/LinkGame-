package com.example.linklink.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.linklink.game.Difficulty;

public class RankingRepository {
    private final RankingDbHelper helper;

    public RankingRepository(Context context) {
        helper = new RankingDbHelper(context.getApplicationContext());
    }

    public int saveResult(String userName, Difficulty difficulty, int score, int seconds, int moves) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(RankingContract.Columns.USER_NAME, sanitizeName(userName));
        values.put(RankingContract.Columns.DIFFICULTY, difficulty.name());
        values.put(RankingContract.Columns.SCORE, score);
        values.put(RankingContract.Columns.SECONDS, seconds);
        values.put(RankingContract.Columns.MOVES, moves);
        values.put(RankingContract.Columns.SPECIES_COUNT, difficulty.getSpeciesCount());
        values.put(RankingContract.Columns.CREATED_AT, System.currentTimeMillis());
        db.insert(RankingContract.Columns.TABLE, null, values);
        return rankFor(difficulty, seconds, moves);
    }

    private int rankFor(Difficulty difficulty, int seconds, int moves) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql = "SELECT COUNT(*) FROM " + RankingContract.Columns.TABLE
                + " WHERE " + RankingContract.Columns.DIFFICULTY + "=?"
                + " AND (" + RankingContract.Columns.SECONDS + "<?"
                + " OR (" + RankingContract.Columns.SECONDS + "=? AND "
                + RankingContract.Columns.MOVES + "<?))";
        try (Cursor cursor = db.rawQuery(sql, new String[]{
                difficulty.name(),
                String.valueOf(seconds),
                String.valueOf(seconds),
                String.valueOf(moves)
        })) {
            return cursor.moveToFirst() ? cursor.getInt(0) + 1 : 1;
        }
    }

    private String sanitizeName(String userName) {
        if (userName == null || userName.trim().isEmpty()) {
            return "Player";
        }
        return userName.trim();
    }
}
