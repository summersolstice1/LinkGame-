package com.example.linklink;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.linklink.ui.FooterView;

public class FailureActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("挑战失败");
        Intent intent = getIntent();
        int seconds = intent.getIntExtra(MainActivity.EXTRA_SECONDS, 0);
        int moves = intent.getIntExtra(MainActivity.EXTRA_MOVES, 0);
        int score = intent.getIntExtra(MainActivity.EXTRA_SCORE, 0);
        int remainingPairs = intent.getIntExtra(MainActivity.EXTRA_REMAINING_PAIRS, 0);
        int clearedPairs = intent.getIntExtra(MainActivity.EXTRA_CLEARED_PAIRS, 0);
        String difficulty = intent.getStringExtra(MainActivity.EXTRA_DIFFICULTY);
        String reason = intent.getStringExtra(MainActivity.EXTRA_RESULT_REASON);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(24), dp(36), dp(24), dp(24));

        TextView title = new TextView(this);
        title.setText("deadlock".equals(reason) ? "无可消除配对" : "时间到，挑战失败");
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        content.addView(title, matchWrap());

        TextView detail = new TextView(this);
        detail.setTextSize(18);
        detail.setGravity(Gravity.CENTER);
        detail.setLineSpacing(8, 1f);
        detail.setPadding(0, dp(18), 0, dp(18));
        detail.setText("难度：" + (difficulty == null ? "-" : difficulty)
                + "\n已用时：" + seconds + " 秒"
                + "\n步数：" + moves
                + "\n分数：" + score
                + "\n已消除：" + clearedPairs + " 对"
                + "\n剩余：" + remainingPairs + " 对");
        content.addView(detail, matchWrap());

        Button retry = new Button(this);
        retry.setText("重新挑战");
        retry.setAllCaps(false);
        retry.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        content.addView(retry, matchWrap());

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
