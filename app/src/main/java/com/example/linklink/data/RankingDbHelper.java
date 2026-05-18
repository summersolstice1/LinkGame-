package com.example.linklink.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class RankingDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "link_rankings.db";
    private static final int DB_VERSION = 2;

    public RankingDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + RankingContract.Columns.TABLE + " ("
                + RankingContract.Columns._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + RankingContract.Columns.USER_NAME + " TEXT NOT NULL, "
                + RankingContract.Columns.DIFFICULTY + " TEXT NOT NULL, "
                + RankingContract.Columns.SCORE + " INTEGER NOT NULL DEFAULT 0, "
                + RankingContract.Columns.SECONDS + " INTEGER NOT NULL, "
                + RankingContract.Columns.MOVES + " INTEGER NOT NULL, "
                + RankingContract.Columns.SPECIES_COUNT + " INTEGER NOT NULL, "
                + RankingContract.Columns.CREATED_AT + " INTEGER NOT NULL"
                + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + RankingContract.Columns.TABLE
                    + " ADD COLUMN " + RankingContract.Columns.SCORE
                    + " INTEGER NOT NULL DEFAULT 0");
        }
    }
}
