package com.jp;

import java.awt.*;

public class Diamond {


    void drawDiamond(Graphics2D g2, Rect r) {
        int cx = r.x + r.w / 2;
        int cy = r.y + r.h / 2;
        Polygon p = new Polygon();
        p.addPoint(cx, r.y);
        p.addPoint(r.x + r.w, cy);
        p.addPoint(cx, r.y + r.h);
        p.addPoint(r.x, cy);
        g2.fillPolygon(p);
    }
}
