package com.jp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

// ====== Game Panel ======
public class GamePanel extends JPanel implements ActionListener {

    private Graphics2D g2;
    // Dim
    private final int W, H;
    private Star star;
    // Loop
    private final Timer timer; // ~60 FPS
    private static final int FPS = 60;
    private static final int FRAME_MS = 1000 / FPS;
    private Ship ship;
    private KeyHandling keyhandler;
    // RNG
    private final Random rng = new Random();

    // Player
    private Rect player;
    private int playerSpeed = 6;
    private int shootCooldown = 0, shootDelay = 8; // frames between shots

    // Bullets & Enemies
    private final List<Rect> bullets = new ArrayList<>();
    private final List<Rect> enemies = new ArrayList<>();
    private int bulletSpeed = 10;
    private int enemyMinSpeed = 2, enemyMaxSpeed = 5;

    // Enemy spawn
    private int spawnCooldown = 0;
    private int spawnDelayMin = 20, spawnDelayMax = 50; // frames

    // Background stars

    private final List<Star> stars = new ArrayList<>();
    private int starCount = 120;

    private PlayerUtil playerUtil;
    private Diamond diamond;
    private OverLayText overlay;
    // Score
    private int score = 0;

    // For storing per-enemy speed
    private final List<Integer> enemySpeeds = new ArrayList<>();

    GamePanel(int width, int height) {


        this.W = width;
        this.H = height;
        setPreferredSize(new Dimension(W, H));
        setBackground(Color.BLACK);
        setFocusable(true);
        this.keyhandler = new KeyHandling(new HandleShutDown(this));
        addKeyListener(keyhandler);
        this.star = new Star(width, height);
        // Init player
        int pw = 36, ph = 28;

        this.player = new Rect(W / 2 - pw / 2, H - ph - 20, pw, ph);

        this.ship = new Ship(g2, player.x, player.y, player.w, player.h);
        this.playerUtil = new PlayerUtil();
        this.diamond = new Diamond();
        this.overlay = new OverLayText(W, H);

        // Init stars
        for (int i = 0; i < starCount; i++) stars.add(star.makeStar(true));

        // Timer
        this.timer = new Timer(FRAME_MS, this);
    }

    void start() {
        timer.start();
    }


    void reset() {
        bullets.clear();
        enemies.clear();
        enemySpeeds.clear();
        score = 0;
        keyhandler.gameOver = false;
        keyhandler.isPaused();
        shootCooldown = 0;
        spawnCooldown = 0;
        player.x = W / 2 - player.w / 2;
        player.y = H - player.h - 20;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (keyhandler.paused) {
            repaint();
            return;
        }
        if (keyhandler.gameOver) {
            repaint();
            return;
        }

        // Update stars (background)
        for (Star s : stars) {
            s.y += s.speed;
            if (s.y >= H) {
                Star ns = star.makeStar(false);
                s.x = ns.x;
                s.y = ns.y;
                s.speed = ns.speed;
                s.size = ns.size;
            }
        }

        // Player movement
        int dx = 0, dy = 0;
        if (keyhandler.left) dx -= playerSpeed;
        if (keyhandler.right) dx += playerSpeed;
        if (keyhandler.up) dy -= playerSpeed;
        if (keyhandler.down) dy += playerSpeed;
        player.x = playerUtil.clamp(player.x + dx, 0, W - player.w);
        player.y = playerUtil.clamp(player.y + dy, 0, H - player.h);

        // Shooting
        if (shootCooldown > 0) shootCooldown--;
        if (keyhandler.shooting && shootCooldown == 0) {
            bullets.add(new Rect(player.x + player.w / 2 - 3, player.y - 12, 6, 12));
            shootCooldown = shootDelay;
        }

        // Update bullets
        for (Iterator<Rect> it = bullets.iterator(); it.hasNext(); ) {
            Rect b = it.next();
            b.y -= bulletSpeed;
            if (b.y + b.h < 0) it.remove();
        }

        // Spawn enemies
        if (spawnCooldown > 0) spawnCooldown--;
        if (spawnCooldown == 0) {
            int ew = 34, eh = 24;
            int ex = rng.nextInt(Math.max(1, W - ew));
            enemies.add(new Rect(ex, -eh, ew, eh));
            enemySpeeds.add(enemyMinSpeed + rng.nextInt(Math.max(1, enemyMaxSpeed - enemyMinSpeed + 1)));
            spawnCooldown = spawnDelayMin + rng.nextInt(Math.max(1, (spawnDelayMax - spawnDelayMin + 1)));
        }

        // Move enemies
        for (int i = 0; i < enemies.size(); i++) {
            Rect en = enemies.get(i);
            int sp = enemySpeeds.get(i);
            en.y += sp;
        }

        // Remove off-screen enemies
        for (int i = enemies.size() - 1; i >= 0; i--) {
            if (enemies.get(i).y > H) {
                enemies.remove(i);
                enemySpeeds.remove(i);
            }
        }

        // Collisions: bullet vs enemy
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Rect b = bullets.get(i);
            boolean hit = false;
            for (int j = enemies.size() - 1; j >= 0; j--) {
                if (b.intersects(enemies.get(j))) {
                    // remove both
                    bullets.remove(i);
                    enemies.remove(j);
                    enemySpeeds.remove(j);
                    score += 10;
                    hit = true;
                    break;
                }
            }
            if (hit) continue;
        }

        // Collisions: enemy vs player
        for (Rect en : enemies) {
            if (en.intersects(player)) {
                keyhandler.gameOver = true;
                break;
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        this.g2 = (Graphics2D) graphics.create();
        // Smooth edges
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Stars
        g2.setColor(new Color(200, 200, 200));
        for (Star s : stars) {
            g2.fillRect(s.x, s.y, s.size, s.size);
        }

        // Player (triangle-ish ship)
        if (!keyhandler.gameOver) {
            ship.drawShip(g2, player.x, player.y, player.w, player.h);
        } else {
            // draw wrecked ship as red block
            g2.setColor(new Color(200, 60, 60));
            g2.fillRect(player.x, player.y, player.w, player.h);
        }

        // Bullets
        g2.setColor(new Color(255, 240, 120));
        for (Rect b : bullets) g2.fillRoundRect(b.x, b.y, b.w, b.h, 4, 4);

        // Enemies (simple diamonds)
        g2.setColor(new Color(255, 120, 120));
        for (Rect en : enemies) diamond.drawDiamond(g2, en);

        // HUD
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        g2.drawString("Score: " + score, 12, 20);
        g2.drawString("←→↑↓ move | SPACE shoot | P pause | R restart", 12, 40);

        if (keyhandler.paused) {
            overlay.drawOverlayText(g2, "PAUSED", "Press P to resume");
        }

        if (keyhandler.gameOver) {
            overlay.drawOverlayText(g2, "GAME OVER", "Score: " + score + "   Press R to restart");
        }

        g2.dispose();
    }




}

