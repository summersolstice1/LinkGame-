package com.example.linklink.ui;

import android.app.Fragment;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.linklink.data.RankingContract;
import com.example.linklink.game.Difficulty;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RankingFragment extends Fragment {
    private LinearLayout list;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        LinearLayout root = new LinearLayout(getActivity());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(18));

        TextView title = new TextView(getActivity());
        title.setText("排行榜");
        title.setTextSize(23);
        root.addView(title);

        Button refresh = new Button(getActivity());
        refresh.setText("刷新");
        refresh.setAllCaps(false);
        refresh.setOnClickListener(v -> loadRankings());
        root.addView(refresh);

        ScrollView scrollView = new ScrollView(getActivity());
        list = new LinearLayout(getActivity());
        list.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(list);
        root.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
        loadRankings();
        return root;
    }

    private void loadRankings() {
        if (list == null || getActivity() == null) {
            return;
        }
        list.removeAllViews();
        String[] projection = {
                RankingContract.Columns.USER_NAME,
                RankingContract.Columns.DIFFICULTY,
                RankingContract.Columns.SCORE,
                RankingContract.Columns.SECONDS,
                RankingContract.Columns.MOVES,
                RankingContract.Columns.CREATED_AT
        };
        try (Cursor cursor = getActivity().getContentResolver().query(
                RankingContract.CONTENT_URI,
                projection,
                null,
                null,
                RankingContract.Columns.SECONDS + " ASC, " + RankingContract.Columns.MOVES + " ASC"
        )) {
            if (cursor == null || cursor.getCount() == 0) {
                TextView empty = row("暂无成绩，先完成一局吧。");
                list.addView(empty);
                return;
            }
            int rank = 1;
            while (cursor.moveToNext()) {
                String user = cursor.getString(0);
                Difficulty difficulty = Difficulty.fromName(cursor.getString(1));
                int score = cursor.getInt(2);
                int seconds = cursor.getInt(3);
                int moves = cursor.getInt(4);
                long createdAt = cursor.getLong(5);
                String date = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(new Date(createdAt));
                list.addView(row(rank + ". " + user
                        + " | " + difficulty.getLabel()
                        + " | " + score + "分"
                        + " | " + seconds + "秒"
                        + " | " + moves + "步"
                        + " | " + date));
                rank++;
            }
        }
    }

    private TextView row(String text) {
        TextView view = new TextView(getActivity());
        view.setText(text);
        view.setTextSize(16);
        view.setPadding(0, dp(10), 0, dp(10));
        return view;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
