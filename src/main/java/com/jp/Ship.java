package com.jp;

import java.awt.*;

public class Ship {
    private Graphics2D g2;
    private  int x ;
    private  int y;
    private  int width;
    private  int height;
    private  Color color;

    Ship(Graphics2D g2, int x, int y, int width, int height) {
        this.g2=g2;
        this.x=x;
        this.y=y;
        this.width=width;
        this.height=height;
        this.color=new Color(90, 190, 255);
    }


    void drawShip(Graphics g2, int x, int y, int w, int h  ) {
        int cx = x + w / 2;
        Polygon p = new Polygon();
        p.addPoint(cx, y);             // nose
        p.addPoint(x, y + h);          // left base
        p.addPoint(x + w, y + h);      // right base
        g2.setColor(color);
        g2.fillPolygon(p);
        // cockpit
        g2.setColor(new Color(230, 255, 255, 180));
        g2.fillOval(cx - 5, y + h / 3, 10, 8);
    }
}
