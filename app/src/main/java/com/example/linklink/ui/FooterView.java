package com.example.linklink.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.TextView;

public final class FooterView {
    private static final String FOOTER_TEXT = "summer的linkgame";

    private FooterView() {
    }

    public static TextView create(Context context) {
        TextView footer = new TextView(context);
        footer.setText(FOOTER_TEXT);
        footer.setGravity(Gravity.CENTER);
        footer.setTextSize(14);
        footer.setTextColor(Color.rgb(71, 85, 105));
        footer.setBackgroundColor(Color.rgb(226, 232, 240));
        footer.setPadding(0, dp(context, 7), 0, dp(context, 7));
        return footer;
    }

    private static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
