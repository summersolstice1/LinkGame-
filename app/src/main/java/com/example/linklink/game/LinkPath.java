package com.example.linklink.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LinkPath {
    private final List<BoardPoint> points;
    private final int turns;

    public LinkPath(List<BoardPoint> points, int turns) {
        this.points = Collections.unmodifiableList(new ArrayList<>(points));
        this.turns = turns;
    }

    public List<BoardPoint> getPoints() {
        return points;
    }

    public int getTurns() {
        return turns;
    }
}
