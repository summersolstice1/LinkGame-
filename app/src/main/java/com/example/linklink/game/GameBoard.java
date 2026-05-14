package com.example.linklink.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Random;

public class GameBoard {
    public static final int ROWS = 8;
    public static final int COLS = 9;

    private static final int[] DR = {-1, 0, 1, 0};
    private static final int[] DC = {0, 1, 0, -1};

    private final int[][] cells = new int[ROWS][COLS];
    private final Random random = new Random();

    public static GameBoard create(Difficulty difficulty) {
        GameBoard board = new GameBoard();
        board.fill(difficulty);
        return board;
    }

    public static GameBoard fromEncoded(String encoded) {
        GameBoard board = new GameBoard();
        if (encoded == null || encoded.trim().isEmpty()) {
            return board;
        }
        String[] values = encoded.split(",");
        for (int i = 0; i < values.length && i < ROWS * COLS; i++) {
            try {
                board.cells[i / COLS][i % COLS] = Integer.parseInt(values[i]);
            } catch (NumberFormatException ignored) {
                board.cells[i / COLS][i % COLS] = 0;
            }
        }
        return board;
    }

    private void fill(Difficulty difficulty) {
        List<Integer> values = new ArrayList<>();
        int pairs = ROWS * COLS / 2;
        int species = difficulty.getSpeciesCount();
        for (int pair = 0; pair < pairs; pair++) {
            int icon = pair < species ? pair + 1 : random.nextInt(species) + 1;
            values.add(icon);
            values.add(icon);
        }
        int attempts = 0;
        do {
            Collections.shuffle(values, random);
            for (int i = 0; i < values.size(); i++) {
                cells[i / COLS][i % COLS] = values.get(i);
            }
            attempts++;
        } while (!hasAvailableMove() && attempts < 200);
        if (!hasAvailableMove()) {
            forceOpeningPair(values);
        }
    }

    public int get(int row, int col) {
        if (!inside(row, col)) {
            return 0;
        }
        return cells[row][col];
    }

    public boolean isSelectable(int row, int col) {
        return inside(row, col) && cells[row][col] != 0;
    }

    public LinkPath tryConnect(int firstRow, int firstCol, int secondRow, int secondCol) {
        if (!inside(firstRow, firstCol) || !inside(secondRow, secondCol)) {
            return null;
        }
        if (firstRow == secondRow && firstCol == secondCol) {
            return null;
        }
        int first = cells[firstRow][firstCol];
        int second = cells[secondRow][secondCol];
        if (first == 0 || first != second) {
            return null;
        }
        return findPath(firstRow, firstCol, secondRow, secondCol);
    }

    public void remove(int firstRow, int firstCol, int secondRow, int secondCol) {
        if (inside(firstRow, firstCol)) {
            cells[firstRow][firstCol] = 0;
        }
        if (inside(secondRow, secondCol)) {
            cells[secondRow][secondCol] = 0;
        }
    }

    public int remainingTiles() {
        int count = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (cells[row][col] != 0) {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean isComplete() {
        return remainingTiles() == 0;
    }

    public boolean hasAvailableMove() {
        return findAvailablePath() != null;
    }

    public LinkPath findAvailablePath() {
        for (int r1 = 0; r1 < ROWS; r1++) {
            for (int c1 = 0; c1 < COLS; c1++) {
                if (cells[r1][c1] == 0) {
                    continue;
                }
                for (int r2 = r1; r2 < ROWS; r2++) {
                    for (int c2 = 0; c2 < COLS; c2++) {
                        if (r1 == r2 && c2 <= c1) {
                            continue;
                        }
                        if (cells[r1][c1] == cells[r2][c2]) {
                            LinkPath path = findPath(r1, c1, r2, c2);
                            if (path != null) {
                                return path;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    public void shuffleRemaining() {
        List<Integer> values = new ArrayList<>();
        List<BoardPoint> positions = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (cells[row][col] != 0) {
                    values.add(cells[row][col]);
                    positions.add(new BoardPoint(row, col));
                }
            }
        }
        if (values.size() < 2) {
            return;
        }
        int attempts = 0;
        do {
            Collections.shuffle(values, random);
            for (int i = 0; i < positions.size(); i++) {
                BoardPoint point = positions.get(i);
                cells[point.row][point.col] = values.get(i);
            }
            attempts++;
        } while (!hasAvailableMove() && attempts < 80);
    }

    public String encode() {
        StringBuilder builder = new StringBuilder();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (builder.length() > 0) {
                    builder.append(',');
                }
                builder.append(cells[row][col]);
            }
        }
        return builder.toString();
    }

    private LinkPath findPath(int firstRow, int firstCol, int secondRow, int secondCol) {
        int startRow = firstRow + 1;
        int startCol = firstCol + 1;
        int targetRow = secondRow + 1;
        int targetCol = secondCol + 1;
        int extRows = ROWS + 2;
        int extCols = COLS + 2;
        int[][][] bestTurns = new int[extRows][extCols][4];
        for (int row = 0; row < extRows; row++) {
            for (int col = 0; col < extCols; col++) {
                for (int dir = 0; dir < 4; dir++) {
                    bestTurns[row][col][dir] = 99;
                }
            }
        }

        Queue<Node> queue = new ArrayDeque<>();
        List<BoardPoint> startPath = new ArrayList<>();
        startPath.add(new BoardPoint(startRow, startCol));
        queue.add(new Node(startRow, startCol, -1, 0, startPath));

        while (!queue.isEmpty()) {
            Node current = queue.remove();
            for (int dir = 0; dir < 4; dir++) {
                int nextRow = current.row + DR[dir];
                int nextCol = current.col + DC[dir];
                if (nextRow < 0 || nextRow >= extRows || nextCol < 0 || nextCol >= extCols) {
                    continue;
                }
                int turns = current.direction == -1 || current.direction == dir
                        ? current.turns
                        : current.turns + 1;
                if (turns > 2) {
                    continue;
                }
                if (!isFree(nextRow, nextCol, startRow, startCol, targetRow, targetCol)) {
                    continue;
                }
                if (bestTurns[nextRow][nextCol][dir] <= turns) {
                    continue;
                }
                bestTurns[nextRow][nextCol][dir] = turns;
                List<BoardPoint> path = new ArrayList<>(current.path);
                if (current.direction != -1 && current.direction != dir) {
                    path.add(new BoardPoint(current.row, current.col));
                }
                if (nextRow == targetRow && nextCol == targetCol) {
                    path.add(new BoardPoint(targetRow, targetCol));
                    return new LinkPath(path, turns);
                }
                queue.add(new Node(nextRow, nextCol, dir, turns, path));
            }
        }
        return null;
    }

    private boolean isFree(int extRow, int extCol, int startRow, int startCol, int targetRow, int targetCol) {
        if (extRow == startRow && extCol == startCol) {
            return true;
        }
        if (extRow == targetRow && extCol == targetCol) {
            return true;
        }
        int row = extRow - 1;
        int col = extCol - 1;
        if (!inside(row, col)) {
            return true;
        }
        return cells[row][col] == 0;
    }

    private boolean inside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    private void forceOpeningPair(List<Integer> values) {
        for (int i = 0; i < values.size(); i++) {
            for (int j = i + 1; j < values.size(); j++) {
                if (values.get(i).equals(values.get(j))) {
                    Collections.swap(values, 0, i);
                    Collections.swap(values, 1, j);
                    for (int index = 0; index < values.size(); index++) {
                        cells[index / COLS][index % COLS] = values.get(index);
                    }
                    return;
                }
            }
        }
    }

    private static class Node {
        final int row;
        final int col;
        final int direction;
        final int turns;
        final List<BoardPoint> path;

        Node(int row, int col, int direction, int turns, List<BoardPoint> path) {
            this.row = row;
            this.col = col;
            this.direction = direction;
            this.turns = turns;
            this.path = path;
        }
    }
}
