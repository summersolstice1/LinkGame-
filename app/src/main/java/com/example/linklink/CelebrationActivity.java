package com.example.linklink;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.linklink.ui.FooterView;

public class CelebrationActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("游戏完成");
        Intent intent = getIntent();
        int seconds = intent.getIntExtra(MainActivity.EXTRA_SECONDS, 0);
        int moves = intent.getIntExtra(MainActivity.EXTRA_MOVES, 0);
        int rank = intent.getIntExtra(MainActivity.EXTRA_RANK, 1);
        int score = intent.getIntExtra(MainActivity.EXTRA_SCORE, 0);
        int clearedPairs = intent.getIntExtra(MainActivity.EXTRA_CLEARED_PAIRS, 0);
        String difficulty = intent.getStringExtra(MainActivity.EXTRA_DIFFICULTY);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(24), dp(36), dp(24), dp(24));

        TextView title = new TextView(this);
        title.setText("恭喜通关！");
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        content.addView(title, matchWrap());

        TextView detail = new TextView(this);
        detail.setTextSize(18);
        detail.setGravity(Gravity.CENTER);
        detail.setLineSpacing(8, 1f);
        detail.setPadding(0, dp(18), 0, dp(18));
        detail.setText("难度：" + (difficulty == null ? "-" : difficulty)
                + "\n耗时：" + seconds + " 秒"
                + "\n步数：" + moves
                + "\n分数：" + score
                + "\n消除：" + clearedPairs + " 对"
                + "\n当前排名：第 " + rank + " 名");
        content.addView(detail, matchWrap());

        Button back = new Button(this);
        back.setText("返回游戏");
        back.setAllCaps(false);
        back.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        content.addView(back, matchWrap());

        root.addView(content, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
        root.addView(FooterView.create(this), matchWrap());
        setContentView(root);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
