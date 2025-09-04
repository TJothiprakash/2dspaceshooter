package com.jp;

import java.awt.*;

public class OverLayText {

    private int W;
    private  int H;
    OverLayText(int width, int height) {
        this.W = width;
        this.H = height;
    }




    void drawOverlayText(Graphics2D g2, String title, String subtitle) {
        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillRect(0, 0, W, H);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 42));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(title);
        g2.drawString(title, (W - tw) / 2, H / 2 - 10);

        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
        fm = g2.getFontMetrics();
        int sw = fm.stringWidth(subtitle);


        g2.drawString(subtitle, (W - sw) / 2, H / 2 + 24);
    }

}
