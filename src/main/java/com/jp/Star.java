package com.jp;

import java.util.Random;

public class Star {
int W,H;
    // RNG
    private final Random rng = new Random();

    int x, y, speed, size;
public Star(int width, int height) {
    this.W = width;
    this.H = height;
}
    Star makeStar(boolean anywhere) {
        Star s = new Star(W,H);
        s.x = rng.nextInt(W);
        s.y = anywhere ? rng.nextInt(H) : -rng.nextInt(H / 4);
        s.speed = 1 + rng.nextInt(3);
        s.size = rng.nextBoolean() ? 2 : 1;
        return s;
    }

}
