package com.example.linklink.ui;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.example.linklink.MainActivity;
import com.example.linklink.data.GameStateStore;
import com.example.linklink.data.SettingsStore;
import com.example.linklink.game.Difficulty;

public class SettingsFragment extends Fragment {
    private SettingsStore settings;
    private GameStateStore gameStateStore;
    private EditText userName;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        settings = new SettingsStore(getActivity());
        gameStateStore = new GameStateStore(getActivity());
        LinearLayout root = new LinearLayout(getActivity());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(18));

        root.addView(title("参数设置"));
        userName = new EditText(getActivity());
        userName.setSingleLine(true);
        userName.setHint("玩家名称");
        userName.setText(settings.getUserName());
        root.addView(userName, matchWrap());

        TextView difficultyTitle = title("默认难度");
        difficultyTitle.setTextSize(18);
        root.addView(difficultyTitle);
        RadioGroup group = new RadioGroup(getActivity());
        group.setOrientation(RadioGroup.VERTICAL);
        addDifficulty(group, Difficulty.EASY);
        addDifficulty(group, Difficulty.MEDIUM);
        addDifficulty(group, Difficulty.HARD);
        group.check(idFor(settings.getDefaultDifficulty()));
        group.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            Difficulty difficulty = difficultyFor(checkedId);
            settings.setDefaultDifficulty(difficulty);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).setCurrentDifficulty(difficulty, false);
            }
        });
        root.addView(group, matchWrap());

        Switch music = new Switch(getActivity());
        music.setText("默认开启背景音乐");
        music.setChecked(settings.isBackgroundMusicEnabled());
        music.setPadding(0, dp(10), 0, dp(10));
        music.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            settings.setBackgroundMusicEnabled(isChecked);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).applyMusicPreference();
            }
        });
        root.addView(music, matchWrap());

        Switch sound = new Switch(getActivity());
        sound.setText("默认开启点击音效");
        sound.setChecked(settings.isSoundEffectsEnabled());
        sound.setPadding(0, dp(10), 0, dp(10));
        sound.setOnCheckedChangeListener((buttonView, isChecked) -> settings.setSoundEffectsEnabled(isChecked));
        root.addView(sound, matchWrap());

        Button clearSavedGame = new Button(getActivity());
        clearSavedGame.setText("清除暂停棋局");
        clearSavedGame.setAllCaps(false);
        clearSavedGame.setOnClickListener(v -> {
            gameStateStore.clear();
            Toast.makeText(getActivity(), "暂停棋局已清除", Toast.LENGTH_SHORT).show();
        });
        root.addView(clearSavedGame, matchWrap());

        Button save = new Button(getActivity());
        save.setText("保存玩家信息");
        save.setAllCaps(false);
        save.setOnClickListener(v -> {
            settings.setUserName(userName.getText().toString());
            Toast.makeText(getActivity(), "设置已保存", Toast.LENGTH_SHORT).show();
        });
        root.addView(save, matchWrap());
        return root;
    }

    private void addDifficulty(RadioGroup group, Difficulty difficulty) {
        RadioButton button = new RadioButton(getActivity());
        button.setId(idFor(difficulty));
        button.setText(difficulty.getLabel() + "（" + difficulty.getSpeciesCount() + "种图标）");
        button.setTextSize(16);
        group.addView(button);
    }

    private int idFor(Difficulty difficulty) {
        return 200 + difficulty.ordinal();
    }

    private Difficulty difficultyFor(int id) {
        for (Difficulty difficulty : Difficulty.values()) {
            if (idFor(difficulty) == id) {
                return difficulty;
            }
        }
        return Difficulty.MEDIUM;
    }

    private TextView title(String text) {
        TextView view = new TextView(getActivity());
        view.setText(text);
        view.setTextSize(22);
        view.setPadding(0, dp(8), 0, dp(8));
        return view;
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
