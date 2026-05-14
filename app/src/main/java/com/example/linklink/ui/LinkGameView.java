package com.example.linklink.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.example.linklink.game.AnimalIcons;
import com.example.linklink.game.BoardPoint;
import com.example.linklink.game.GameBoard;
import com.example.linklink.game.LinkPath;

import java.util.Collections;
import java.util.List;

public class LinkGameView extends View {
    public interface OnTileClickListener {
        void onTileClick(int row, int col);
    }

    private final Paint tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private GameBoard board;
    private OnTileClickListener listener;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private List<BoardPoint> linkPoints = Collections.emptyList();
    private float linkProgress = 0f;
    private ValueAnimator linkAnimator;

    public LinkGameView(Context context) {
        super(context);
        init();
    }

    public LinkGameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setFocusable(true);
        setLongClickable(true);
        textPaint.setColor(Color.rgb(15, 23, 42));
        textPaint.setTextAlign(Paint.Align.CENTER);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(dp(2));
        strokePaint.setColor(Color.rgb(15, 118, 110));
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setStrokeWidth(dp(4));
        linePaint.setColor(Color.rgb(244, 114, 182));
    }

    public void setBoard(GameBoard board) {
        this.board = board;
        selectedRow = -1;
        selectedCol = -1;
        invalidate();
    }

    public void setOnTileClickListener(OnTileClickListener listener) {
        this.listener = listener;
    }

    public void setSelected(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        invalidate();
    }

    public void clearSelected() {
        selectedRow = -1;
        selectedCol = -1;
        invalidate();
    }

    public void showLink(LinkPath path) {
        if (path == null) {
            return;
        }
        linkPoints = path.getPoints();
        if (linkAnimator != null) {
            linkAnimator.cancel();
        }
        linkAnimator = ValueAnimator.ofFloat(0f, 1f);
        linkAnimator.setDuration(260);
        linkAnimator.addUpdateListener(animation -> {
            linkProgress = (float) animation.getAnimatedValue();
            invalidate();
            if (linkProgress >= 1f) {
                postDelayed(() -> {
                    linkPoints = Collections.emptyList();
                    invalidate();
                }, 80);
            }
        });
        linkAnimator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.rgb(248, 250, 252));
        if (board == null) {
            drawEmpty(canvas);
            return;
        }
        float tile = tileSize();
        float left = boardLeft(tile);
        float top = boardTop(tile);
        float gap = Math.max(dp(3), tile * 0.06f);

        for (int row = 0; row < GameBoard.ROWS; row++) {
            for (int col = 0; col < GameBoard.COLS; col++) {
                int value = board.get(row, col);
                if (value == 0) {
                    continue;
                }
                float x = left + col * tile;
                float y = top + row * tile;
                rect.set(x + gap, y + gap, x + tile - gap, y + tile - gap);
                tilePaint.setStyle(Paint.Style.FILL);
                tilePaint.setColor(AnimalIcons.colorFor(value));
                canvas.drawRoundRect(rect, dp(7), dp(7), tilePaint);
                strokePaint.setColor(row == selectedRow && col == selectedCol
                        ? Color.rgb(15, 118, 110)
                        : Color.argb(80, 15, 23, 42));
                strokePaint.setStrokeWidth(row == selectedRow && col == selectedCol ? dp(3) : dp(1));
                canvas.drawRoundRect(rect, dp(7), dp(7), strokePaint);

                textPaint.setTextSize(tile * 0.48f);
                Paint.FontMetrics metrics = textPaint.getFontMetrics();
                float centerY = rect.centerY() - (metrics.ascent + metrics.descent) / 2f;
                canvas.drawText(AnimalIcons.iconFor(value), rect.centerX(), centerY, textPaint);
            }
        }
        drawLink(canvas, tile, left, top);
    }

    private void drawEmpty(Canvas canvas) {
        textPaint.setTextSize(dp(18));
        textPaint.setColor(Color.rgb(71, 85, 105));
        canvas.drawText("准备开始", getWidth() / 2f, getHeight() / 2f, textPaint);
        textPaint.setColor(Color.rgb(15, 23, 42));
    }

    private void drawLink(Canvas canvas, float tile, float left, float top) {
        if (linkPoints.isEmpty()) {
            return;
        }
        linePaint.setAlpha((int) (255 * (1f - Math.max(0f, linkProgress - 0.65f) / 0.35f)));
        Path path = new Path();
        for (int i = 0; i < linkPoints.size(); i++) {
            BoardPoint point = linkPoints.get(i);
            float x = left + (point.col - 1 + 0.5f) * tile;
            float y = top + (point.row - 1 + 0.5f) * tile;
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        canvas.drawPath(path, linePaint);
        linePaint.setAlpha(255);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            performClick();
            BoardPoint point = cellAt(event.getX(), event.getY());
            if (point != null && listener != null && board != null && board.isSelectable(point.row, point.col)) {
                listener.onTileClick(point.row, point.col);
            }
            return true;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private BoardPoint cellAt(float x, float y) {
        float tile = tileSize();
        float left = boardLeft(tile);
        float top = boardTop(tile);
        int col = (int) ((x - left) / tile);
        int row = (int) ((y - top) / tile);
        if (row < 0 || row >= GameBoard.ROWS || col < 0 || col >= GameBoard.COLS) {
            return null;
        }
        return new BoardPoint(row, col);
    }

    private float tileSize() {
        float widthTile = getWidth() / (float) GameBoard.COLS;
        float heightTile = getHeight() / (float) GameBoard.ROWS;
        return Math.max(1f, Math.min(widthTile, heightTile));
    }

    private float boardLeft(float tile) {
        return (getWidth() - tile * GameBoard.COLS) / 2f;
    }

    private float boardTop(float tile) {
        return (getHeight() - tile * GameBoard.ROWS) / 2f;
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
