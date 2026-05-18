package com.example.linklink.data;

import android.net.Uri;
import android.provider.BaseColumns;

public final class RankingContract {
    public static final String AUTHORITY = "com.example.linklink.rankings";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/rankings");

    private RankingContract() {
    }

    public static final class Columns implements BaseColumns {
        public static final String TABLE = "rankings";
        public static final String USER_NAME = "user_name";
        public static final String DIFFICULTY = "difficulty";
        public static final String SCORE = "score";
        public static final String SECONDS = "seconds";
        public static final String MOVES = "moves";
        public static final String SPECIES_COUNT = "species_count";
        public static final String CREATED_AT = "created_at";

        private Columns() {
        }
    }
}
