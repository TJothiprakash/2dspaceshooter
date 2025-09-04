package com.jp;

public class Test {
}
/*import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class SpaceShooter2D {

    // ====== Entry Point ======
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("2D Space Shooter - JP Edition");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setResizable(false);
            GamePanel panel = new GamePanel(800, 600);
            f.setContentPane(panel);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            panel.start();
        });
    }

    // ====== Game Panel ======
    static class GamePanel extends JPanel implements ActionListener, KeyListener {
        // Dim
        private final int W, H;
        // Loop
        private final Timer timer; // ~60 FPS
        private static final int FPS = 60;
        private static final int FRAME_MS = 1000 / FPS;

        // RNG
        private final Random rng = new Random();

        // Player
        private Rect player;
        private int playerSpeed = 6;
        private boolean up, down, left, right, shooting, gameOver, paused;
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
        private static class Star { int x, y, speed, size; }
        private final List<Star> stars = new ArrayList<>();
        private int starCount = 120;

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
            addKeyListener(this);

            // Init player
            int pw = 36, ph = 28;
            this.player = new Rect(W / 2 - pw / 2, H - ph - 20, pw, ph);

            // Init stars
            for (int i = 0; i < starCount; i++) stars.add(makeStar(true));

            // Timer
            this.timer = new Timer(FRAME_MS, this);
        }

        void start() { timer.start(); }

        private Star makeStar(boolean anywhere) {
            Star s = new Star();
            s.x = rng.nextInt(W);
            s.y = anywhere ? rng.nextInt(H) : -rng.nextInt(H / 4);
            s.speed = 1 + rng.nextInt(3);
            s.size = rng.nextBoolean() ? 2 : 1;
            return s;
        }

        private void reset() {
            bullets.clear();
            enemies.clear();
            enemySpeeds.clear();
            score = 0;
            gameOver = false;
            paused = false;
            shootCooldown = 0;
            spawnCooldown = 0;
            player.x = W / 2 - player.w / 2;
            player.y = H - player.h - 20;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (paused) { repaint(); return; }
            if (gameOver) { repaint(); return; }

            // Update stars (background)
            for (Star s : stars) {
                s.y += s.speed;
                if (s.y >= H) {
                    Star ns = makeStar(false);
                    s.x = ns.x; s.y = ns.y; s.speed = ns.speed; s.size = ns.size;
                }
            }

            // Player movement
            int dx = 0, dy = 0;
            if (left)  dx -= playerSpeed;
            if (right) dx += playerSpeed;
            if (up)    dy -= playerSpeed;
            if (down)  dy += playerSpeed;
            player.x = clamp(player.x + dx, 0, W - player.w);
            player.y = clamp(player.y + dy, 0, H - player.h);

            // Shooting
            if (shootCooldown > 0) shootCooldown--;
            if (shooting && shootCooldown == 0) {
                bullets.add(new Rect(player.x + player.w / 2 - 3, player.y - 12, 6, 12));
                shootCooldown = shootDelay;
            }

            // Update bullets
            for (Iterator<Rect> it = bullets.iterator(); it.hasNext();) {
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
                    gameOver = true;
                    break;
                }
            }

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();

            // Smooth edges
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Stars
            g2.setColor(new Color(200, 200, 200));
            for (Star s : stars) {
                g2.fillRect(s.x, s.y, s.size, s.size);
            }

            // Player (triangle-ish ship)
            if (!gameOver) {
                drawShip(g2, player.x, player.y, player.w, player.h, new Color(90, 190, 255));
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
            for (Rect en : enemies) drawDiamond(g2, en);

            // HUD
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
            g2.drawString("Score: " + score, 12, 20);
            g2.drawString("←→↑↓ move | SPACE shoot | P pause | R restart", 12, 40);

            if (paused) {
                drawOverlayText(g2, "PAUSED", "Press P to resume");
            }

            if (gameOver) {
                drawOverlayText(g2, "GAME OVER", "Score: " + score + "   Press R to restart");
            }

            g2.dispose();
        }

        private void drawShip(Graphics2D g2, int x, int y, int w, int h, Color c) {
            int cx = x + w / 2;
            Polygon p = new Polygon();
            p.addPoint(cx, y);             // nose
            p.addPoint(x, y + h);          // left base
            p.addPoint(x + w, y + h);      // right base
            g2.setColor(c);
            g2.fillPolygon(p);
            // cockpit
            g2.setColor(new Color(230, 255, 255, 180));
            g2.fillOval(cx - 5, y + h / 3, 10, 8);
        }

        private void drawDiamond(Graphics2D g2, Rect r) {
            int cx = r.x + r.w / 2;
            int cy = r.y + r.h / 2;
            Polygon p = new Polygon();
            p.addPoint(cx, r.y);
            p.addPoint(r.x + r.w, cy);
            p.addPoint(cx, r.y + r.h);
            p.addPoint(r.x, cy);
            g2.fillPolygon(p);
        }

        private void drawOverlayText(Graphics2D g2, String title, String subtitle) {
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

        // Utils
        private int clamp(int v, int lo, int hi) {
            return Math.max(lo, Math.min(hi, v));
        }

        // Key handling
        @Override public void keyTyped(KeyEvent e) { }
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT  -> left = true;
                case KeyEvent.VK_RIGHT -> right = true;
                case KeyEvent.VK_UP    -> up = true;
                case KeyEvent.VK_DOWN  -> down = true;
                case KeyEvent.VK_SPACE -> shooting = true;
                case KeyEvent.VK_P     -> paused = !paused;
                case KeyEvent.VK_R     -> { if (gameOver) reset(); }
                default -> {}
            }
        }
        @Override
        public void keyReleased(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT  -> left = false;
                case KeyEvent.VK_RIGHT -> right = false;
                case KeyEvent.VK_UP    -> up = false;
                case KeyEvent.VK_DOWN  -> down = false;
                case KeyEvent.VK_SPACE -> shooting = false;
                default -> {}
            }
        }
    }

    // Simple rectangle struct with intersects
    static class Rect {
        int x, y, w, h;
        Rect(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
        boolean intersects(Rect o) {
            return this.x < o.x + o.w && this.x + this.w > o.x &&
                   this.y < o.y + o.h && this.y + this.h > o.y;
        }
    }
}
*/