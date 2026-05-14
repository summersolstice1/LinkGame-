package com.example.linklink.ui;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

public class HelpFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ScrollView scrollView = new ScrollView(getActivity());
        TextView textView = new TextView(getActivity());
        textView.setTextSize(17);
        textView.setLineSpacing(6, 1f);
        textView.setPadding(dp(20), dp(20), dp(20), dp(20));
        textView.setText("游戏说明\n\n"
                + "1. 棋盘为 8 x 9，共 72 个图标，点击两个相同图标即可尝试消除。\n\n"
                + "2. 连接规则遵守经典连连看：路径不能穿过未消除图标，且拐点小于 3 个，也就是最多 2 个拐点。\n\n"
                + "3. 难度可在系统选项菜单或参数设置中切换：简单 10 种图标，中等 15 种图标，困难 25 种图标。\n\n"
                + "4. 每局采用限时倒计时：简单 5 分钟，中等 4 分钟，困难 3 分钟。时间耗尽会进入失败页面。\n\n"
                + "5. 长按游戏区域可以打开上下文菜单，选择打乱重排或重新开局。\n\n"
                + "6. 胜利会保存排行榜，并通过广播打开祝贺页面。连续游戏超过 2 分钟会收到通知提醒。");
        scrollView.addView(textView);
        return scrollView;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
