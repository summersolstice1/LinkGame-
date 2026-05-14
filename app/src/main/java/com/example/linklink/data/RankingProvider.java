package com.example.linklink.data;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

public class RankingProvider extends ContentProvider {
    private static final int RANKINGS = 1;
    private static final int RANKING_ID = 2;
    private static final UriMatcher MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        MATCHER.addURI(RankingContract.AUTHORITY, "rankings", RANKINGS);
        MATCHER.addURI(RankingContract.AUTHORITY, "rankings/#", RANKING_ID);
    }

    private RankingDbHelper helper;

    @Override
    public boolean onCreate() {
        helper = new RankingDbHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String order = sortOrder == null || sortOrder.trim().isEmpty()
                ? RankingContract.Columns.SECONDS + " ASC, " + RankingContract.Columns.MOVES + " ASC"
                : sortOrder;
        Cursor cursor;
        if (MATCHER.match(uri) == RANKING_ID) {
            String id = uri.getLastPathSegment();
            cursor = db.query(RankingContract.Columns.TABLE, projection,
                    RankingContract.Columns._ID + "=?", new String[]{id},
                    null, null, order);
        } else {
            cursor = db.query(RankingContract.Columns.TABLE, projection, selection, selectionArgs,
                    null, null, order, "50");
        }
        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        if (MATCHER.match(uri) == RANKING_ID) {
            return "vnd.android.cursor.item/vnd.com.example.linklink.ranking";
        }
        return "vnd.android.cursor.dir/vnd.com.example.linklink.ranking";
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        if (MATCHER.match(uri) != RANKINGS) {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        SQLiteDatabase db = helper.getWritableDatabase();
        long id = db.insert(RankingContract.Columns.TABLE, null, values);
        Uri inserted = ContentUris.withAppendedId(RankingContract.CONTENT_URI, id);
        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(inserted, null);
        }
        return inserted;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int count = db.delete(RankingContract.Columns.TABLE, selection, selectionArgs);
        if (count > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return count;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int count = db.update(RankingContract.Columns.TABLE, values, selection, selectionArgs);
        if (count > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return count;
    }
}
