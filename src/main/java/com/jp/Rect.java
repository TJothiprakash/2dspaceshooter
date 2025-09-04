package com.jp;
 public class Rect {
    int x, y, w, h;
    Rect(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
    boolean intersects(Rect o) {
        return this.x < o.x + o.w && this.x + this.w > o.x &&
                this.y < o.y + o.h && this.y + this.h > o.y;
    }
}
