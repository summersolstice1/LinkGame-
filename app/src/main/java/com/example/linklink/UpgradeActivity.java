package com.example.linklink;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.linklink.ui.FooterView;

public class UpgradeActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("版本检查");
        int current = getIntent().getIntExtra("current", 1);
        int required = getIntent().getIntExtra("required", 2);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(24), dp(36), dp(24), dp(24));

        TextView title = new TextView(this);
        title.setText("检测到旧版本数据");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        content.addView(title, matchWrap());

        TextView detail = new TextView(this);
        detail.setTextSize(17);
        detail.setGravity(Gravity.CENTER);
        detail.setLineSpacing(7, 1f);
        detail.setPadding(0, dp(16), 0, dp(16));
        detail.setText("当前数据版本：" + current
                + "\n推荐版本：" + required
                + "\n这里演示使用 Intent 跳转到版本升级页面。");
        content.addView(detail, matchWrap());

        Button continueGame = new Button(this);
        continueGame.setText("继续进入游戏");
        continueGame.setAllCaps(false);
        continueGame.setOnClickListener(v -> finish());
        content.addView(continueGame, matchWrap());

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
