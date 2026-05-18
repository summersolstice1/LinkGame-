package com.example.linklink.ui;

import android.app.Fragment;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.linklink.MainActivity;
import com.example.linklink.data.GameStateStore;
import com.example.linklink.data.RankingRepository;
import com.example.linklink.data.SettingsStore;
import com.example.linklink.game.Difficulty;
import com.example.linklink.game.GameBoard;
import com.example.linklink.game.LinkPath;
import com.example.linklink.receiver.GameResultReceiver;

public class GameFragment extends Fragment {
    private static final String ARG_DIFFICULTY = "difficulty";
    private static final int MENU_SHUFFLE = 1;
    private static final int MENU_RESTART = 2;
    private static final int MENU_HINT = 3;
    private static final int TOTAL_PAIRS = GameBoard.ROWS * GameBoard.COLS / 2;
    private static final int AUTO_HINT_DELAY_MS = 5000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!running) {
                return;
            }
            updateRemainingFromClock();
            updateHeader();
            if (remainingSeconds <= 0) {
                failGame();
                return;
            }
            if (elapsedSeconds >= 120 && !timeNotificationSent && getActivity() instanceof MainActivity) {
                timeNotificationSent = true;
                ((MainActivity) getActivity()).showPlayTimeNotification(elapsedSeconds);
            }
            if (remainingSeconds == 30 && !timeRunningOutNotificationSent
                    && getActivity() instanceof MainActivity) {
                timeRunningOutNotificationSent = true;
                ((MainActivity) getActivity()).showTimeRunningOutNotification(remainingSeconds);
            }
            handler.postDelayed(this, 250);
        }
    };

    private LinkGameView boardView;
    private TextView countdownView;
    private ProgressBar countdownProgress;
    private TextView timerView;
    private TextView statusView;
    private Button pauseButton;
    private SettingsStore settings;
    private GameStateStore stateStore;
    private GameBoard board;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private ToneGenerator toneGenerator;
    private boolean running;
    private boolean gameEnded;
    private boolean timeNotificationSent;
    private boolean timeRunningOutNotificationSent;
    private int elapsedSeconds;
    private int remainingSeconds;
    private int timeLimitSeconds;
    private int moves;
    private int matches;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private long deadlineRealtimeMs;

    private final Runnable autoHintRunnable = () -> {
        if (!running || gameEnded || board == null || selectedRow >= 0) {
            return;
        }
        showHint(true);
        scheduleAutoHint();
    };

    public static GameFragment newInstance(String difficultyName) {
        GameFragment fragment = new GameFragment();
        Bundle args = new Bundle();
        args.putString(ARG_DIFFICULTY, difficultyName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settings = new SettingsStore(getActivity());
        stateStore = new GameStateStore(getActivity());
        if (getArguments() != null) {
            difficulty = Difficulty.fromName(getArguments().getString(ARG_DIFFICULTY));
        } else {
            difficulty = settings.getDefaultDifficulty();
        }
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 55);
        } catch (RuntimeException ignored) {
            toneGenerator = null;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        LinearLayout root = new LinearLayout(getActivity());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(10), dp(12), dp(10));

        LinearLayout countdownPanel = new LinearLayout(getActivity());
        countdownPanel.setOrientation(LinearLayout.VERTICAL);
        countdownPanel.setGravity(Gravity.CENTER);
        countdownPanel.setPadding(dp(10), dp(8), dp(10), dp(8));
        countdownView = new TextView(getActivity());
        countdownView.setText("倒计时 --:--");
        countdownView.setTextSize(28);
        countdownView.setGravity(Gravity.CENTER);
        countdownView.setTypeface(Typeface.DEFAULT_BOLD);
        countdownView.setTextColor(Color.rgb(15, 118, 110));
        countdownPanel.addView(countdownView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        countdownProgress = new ProgressBar(getActivity(), null, android.R.attr.progressBarStyleHorizontal);
        countdownProgress.setMax(100);
        countdownProgress.setProgress(100);
        countdownPanel.addView(countdownProgress, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(12)
        ));
        root.addView(countdownPanel);

        LinearLayout header = new LinearLayout(getActivity());
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);
        timerView = infoText();
        statusView = infoText();
        header.addView(timerView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(statusView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header);

        boardView = new LinkGameView(getActivity());
        boardView.setOnTileClickListener(this::handleTileClick);
        registerForContextMenu(boardView);
        boardView.setOnLongClickListener(v -> {
            getActivity().openContextMenu(v);
            return true;
        });
        root.addView(boardView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));

        LinearLayout tools = new LinearLayout(getActivity());
        tools.setGravity(Gravity.CENTER);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.addView(toolButton("新局", v -> startNewGame(difficulty)), toolParams());
        tools.addView(toolButton("打乱", v -> shuffleBoard()), toolParams());
        tools.addView(toolButton("提示", v -> showHint()), toolParams());
        pauseButton = toolButton("暂停", v -> togglePause());
        tools.addView(pauseButton, toolParams());
        Button more = toolButton("更多", this::showPopup);
        tools.addView(more, toolParams());
        root.addView(tools);

        restoreOrStart();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (board != null && !board.isComplete() && !gameEnded) {
            running = true;
            startTimer();
        }
    }

    @Override
    public void onPause() {
        updateRemainingFromClock();
        saveProgress();
        running = false;
        handler.removeCallbacks(ticker);
        cancelAutoHint();
        super.onPause();
    }

    @Override
    public void onDestroy() {
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
        super.onDestroy();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle("游戏操作");
        menu.add(0, MENU_SHUFFLE, 0, "打乱重排");
        menu.add(0, MENU_HINT, 1, "显示提示");
        menu.add(0, MENU_RESTART, 2, "重新开局");
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (item.getItemId() == MENU_SHUFFLE) {
            shuffleBoard();
            return true;
        }
        if (item.getItemId() == MENU_HINT) {
            showHint();
            return true;
        }
        if (item.getItemId() == MENU_RESTART) {
            startNewGame(difficulty);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    public void startNewGame(Difficulty difficulty) {
        this.difficulty = difficulty;
        board = GameBoard.create(difficulty);
        timeLimitSeconds = difficulty.getTimeLimitSeconds();
        remainingSeconds = timeLimitSeconds;
        elapsedSeconds = 0;
        moves = 0;
        matches = 0;
        selectedRow = -1;
        selectedCol = -1;
        timeNotificationSent = false;
        timeRunningOutNotificationSent = false;
        gameEnded = false;
        running = true;
        if (stateStore != null) {
            stateStore.clear();
        }
        if (boardView != null) {
            boardView.setBoard(board);
            boardView.clearSelected();
        }
        updateHeader();
        startTimer();
    }

    private void restoreOrStart() {
        GameStateStore.SavedGame saved = stateStore.load();
        if (saved != null && saved.board.remainingTiles() > 0) {
            board = saved.board;
            difficulty = saved.difficulty;
            timeLimitSeconds = saved.timeLimitSeconds;
            remainingSeconds = Math.max(0, saved.remainingSeconds);
            elapsedSeconds = saved.seconds;
            moves = saved.moves;
            matches = saved.matches;
            timeNotificationSent = elapsedSeconds >= 120;
            timeRunningOutNotificationSent = remainingSeconds <= 30;
            gameEnded = false;
            running = true;
            boardView.setBoard(board);
            updateHeader();
            if (remainingSeconds <= 0) {
                failGame();
            } else {
                startTimer();
                Toast.makeText(getActivity(), "已恢复上次暂停的棋局", Toast.LENGTH_SHORT).show();
            }
        } else {
            startNewGame(difficulty);
        }
    }

    private void handleTileClick(int row, int col) {
        if (!running || gameEnded || board == null) {
            return;
        }
        scheduleAutoHint();
        playTone(ToneGenerator.TONE_PROP_BEEP);
        if (selectedRow < 0) {
            select(row, col);
            return;
        }
        if (selectedRow == row && selectedCol == col) {
            clearSelection();
            return;
        }
        moves++;
        LinkPath path = board.tryConnect(selectedRow, selectedCol, row, col);
        if (path != null) {
            int firstRow = selectedRow;
            int firstCol = selectedCol;
            board.remove(firstRow, firstCol, row, col);
            matches++;
            clearSelection();
            boardView.showLink(path);
            playTone(ToneGenerator.TONE_PROP_ACK);
            if (board.isComplete()) {
                finishGame();
                return;
            }
            if (!board.hasAvailableMove()) {
                failGame("deadlock");
                return;
            }
            boardView.invalidate();
        } else {
            playTone(ToneGenerator.TONE_PROP_NACK);
            select(row, col);
        }
        updateHeader();
        saveProgress();
    }

    private void finishGame() {
        updateRemainingFromClock();
        running = false;
        gameEnded = true;
        handler.removeCallbacks(ticker);
        cancelAutoHint();
        stateStore.clear();
        RankingRepository repository = new RankingRepository(getActivity());
        int score = calculateScore();
        int rank = repository.saveResult(settings.getUserName(), difficulty, score, elapsedSeconds, moves);
        updateHeader();
        broadcastGameResult(true, score, rank, "win");
    }

    private void failGame() {
        failGame("time_up");
    }

    private void failGame(String reason) {
        if (gameEnded) {
            return;
        }
        updateRemainingFromClock();
        if ("time_up".equals(reason)) {
            remainingSeconds = 0;
            elapsedSeconds = timeLimitSeconds;
        }
        running = false;
        gameEnded = true;
        handler.removeCallbacks(ticker);
        cancelAutoHint();
        clearSelection();
        if (stateStore != null) {
            stateStore.clear();
        }
        updateHeader();
        broadcastGameResult(false, calculateScore(), 0, reason);
    }

    private void broadcastGameResult(boolean win, int score, int rank, String reason) {
        Intent broadcast = new Intent(win ? MainActivity.ACTION_GAME_FINISHED : MainActivity.ACTION_GAME_FAILED);
        broadcast.setClass(getActivity(), GameResultReceiver.class);
        broadcast.putExtra(MainActivity.EXTRA_SECONDS, elapsedSeconds);
        broadcast.putExtra(MainActivity.EXTRA_MOVES, moves);
        broadcast.putExtra(MainActivity.EXTRA_SCORE, score);
        broadcast.putExtra(MainActivity.EXTRA_DIFFICULTY, difficulty.getLabel());
        broadcast.putExtra(MainActivity.EXTRA_CLEARED_PAIRS, matches);
        broadcast.putExtra(MainActivity.EXTRA_REMAINING_PAIRS, board == null ? 0 : board.remainingTiles() / 2);
        broadcast.putExtra(MainActivity.EXTRA_RESULT_REASON, reason);
        if (win) {
            broadcast.putExtra(MainActivity.EXTRA_RANK, rank);
        }
        getActivity().sendBroadcast(broadcast);
    }

    private void shuffleBoard() {
        if (board == null || board.isComplete() || gameEnded) {
            return;
        }
        board.shuffleRemaining();
        clearSelection();
        moves++;
        updateHeader();
        saveProgress();
        scheduleAutoHint();
        Toast.makeText(getActivity(), "已打乱重排", Toast.LENGTH_SHORT).show();
    }

    private void showHint() {
        showHint(false);
    }

    private void showHint(boolean automatic) {
        if (board == null || gameEnded) {
            return;
        }
        LinkPath path = board.findAvailablePath();
        if (path == null) {
            if (automatic) {
                failGame("deadlock");
            } else {
                Toast.makeText(getActivity(), "当前没有可连接对子，请打乱", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        boardView.showLink(path);
        if (!automatic) {
            Toast.makeText(getActivity(), "粉色连线处有可消除对子", Toast.LENGTH_SHORT).show();
        }
    }

    private void togglePause() {
        if (board == null || board.isComplete() || gameEnded) {
            return;
        }
        running = !running;
        if (running) {
            pauseButton.setText("暂停");
            startTimer();
            scheduleAutoHint();
        } else {
            updateRemainingFromClock();
            pauseButton.setText("继续");
            saveProgress();
            handler.removeCallbacks(ticker);
            cancelAutoHint();
        }
    }

    private void showPopup(View anchor) {
        PopupMenu popupMenu = new PopupMenu(getActivity(), anchor);
        popupMenu.getMenu().add(0, MENU_SHUFFLE, 0, "打乱重排");
        popupMenu.getMenu().add(0, MENU_HINT, 1, "显示提示");
        popupMenu.getMenu().add(0, MENU_RESTART, 2, "重新开局");
        popupMenu.setOnMenuItemClickListener(this::onContextItemSelected);
        popupMenu.show();
    }

    private void select(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        boardView.setSelected(row, col);
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        boardView.clearSelected();
    }

    private void saveProgress() {
        if (stateStore != null && board != null && !board.isComplete() && !gameEnded) {
            stateStore.save(board, difficulty, elapsedSeconds, remainingSeconds,
                    timeLimitSeconds, moves, matches);
        }
    }

    private void startTimer() {
        handler.removeCallbacks(ticker);
        deadlineRealtimeMs = SystemClock.elapsedRealtime() + remainingSeconds * 1000L;
        handler.post(ticker);
        scheduleAutoHint();
    }

    private void updateHeader() {
        if (timerView == null || statusView == null) {
            return;
        }
        int score = calculateScore();
        int timerColor = remainingSeconds <= 30 && !gameEnded
                ? Color.rgb(185, 28, 28)
                : Color.rgb(15, 118, 110);
        if (countdownView != null) {
            countdownView.setText("倒计时 " + formatTime(remainingSeconds));
            countdownView.setTextColor(timerColor);
        }
        if (countdownProgress != null) {
            countdownProgress.setMax(Math.max(1, timeLimitSeconds));
            countdownProgress.setProgress(Math.max(0, remainingSeconds));
        }
        timerView.setText("用时 " + formatTime(elapsedSeconds));
        timerView.setTextColor(timerColor);
        int remainingPairs = board == null ? 0 : board.remainingTiles() / 2;
        statusView.setText("分数 " + score + " | 步数 " + moves
                + "\n" + difficulty.getLabel() + " | " + matches + "/" + TOTAL_PAIRS + " 对");
    }

    private void updateRemainingFromClock() {
        if (!running || deadlineRealtimeMs <= 0) {
            return;
        }
        long millisLeft = deadlineRealtimeMs - SystemClock.elapsedRealtime();
        remainingSeconds = (int) Math.max(0, (millisLeft + 999) / 1000);
        elapsedSeconds = Math.min(timeLimitSeconds, timeLimitSeconds - remainingSeconds);
    }

    private int calculateScore() {
        int timeBonus = remainingSeconds * 10;
        int matchBonus = matches * difficulty.getSpeciesCount();
        int movePenalty = moves * 2;
        return Math.max(0, 1000 + timeBonus + matchBonus - movePenalty);
    }

    private void scheduleAutoHint() {
        cancelAutoHint();
        if (running && !gameEnded) {
            handler.postDelayed(autoHintRunnable, AUTO_HINT_DELAY_MS);
        }
    }

    private void cancelAutoHint() {
        handler.removeCallbacks(autoHintRunnable);
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int remain = seconds % 60;
        return String.format("%02d:%02d", minutes, remain);
    }

    private void playTone(int tone) {
        if (!settings.isSoundEffectsEnabled() || toneGenerator == null) {
            return;
        }
        toneGenerator.startTone(tone, 70);
    }

    private TextView infoText() {
        TextView view = new TextView(getActivity());
        view.setTextSize(15);
        view.setGravity(Gravity.CENTER);
        view.setPadding(0, dp(6), 0, dp(6));
        return view;
    }

    private Button toolButton(String text, View.OnClickListener listener) {
        Button button = new Button(getActivity());
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(listener);
        return button;
    }

    private LinearLayout.LayoutParams toolParams() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
