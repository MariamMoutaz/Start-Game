import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.prefs.Preferences;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SnakeGame extends JPanel implements ActionListener {

    private final int width;
    private final int height;
    private final int cellSize = 25;
    private final Random random = new Random();
    private final Preferences prefs = Preferences.userNodeForPackage(SnakeGame.class);

    private boolean gameStarted = false;
    private boolean gameOver = false;
    private boolean paused = false;

    private GamePoint food;
    private GamePoint bonusFood = null;
    private long bonusSpawnTime = 0;
    private static final long BONUS_LIFETIME_MS = 5000;

    private Timer renderTimer;
    private long lastTickNanos;
    private double accumulatorMs = 0;
    private int delay = 140;

    private Direction direction = Direction.RIGHT;
    private Direction newDirection = Direction.RIGHT;
    private final List<GamePoint> snake = new ArrayList<>();
    private List<GamePoint> prevSnake = new ArrayList<>();

    private int score = 0;
    private int highScore = 0;
    private int comboCount = 1;
    private long lastEatTime = 0;
    private static final long COMBO_WINDOW_MS = 3000;
    private int foodEatenCount = 0;

    private final List<Particle> particles = new ArrayList<>();

    private double shakeMagnitude = 0;
    private double flashAlpha = 0;
    private double globalTimeMs = 0;

    // ===== Cyberpunk neon palette =====
    private final Color COLOR_BG_TOP = new Color(8, 6, 20);
    private final Color COLOR_BG_BOTTOM = new Color(16, 10, 30);
    private final Color COLOR_GRID = new Color(0, 255, 255, 18);
    private final Color COLOR_CYAN = new Color(0, 255, 255);
    private final Color COLOR_MAGENTA = new Color(255, 0, 170);
    private final Color COLOR_VIOLET = new Color(150, 40, 255);
    private final Color COLOR_FOOD = new Color(255, 20, 147);
    private final Color COLOR_BONUS = new Color(255, 215, 0);
    private final Color COLOR_TEXT = new Color(220, 245, 255);

    public SnakeGame(final int width, final int height) {
        this.width = width;
        this.height = height;
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.BLACK);
        setFocusable(true);
        highScore = prefs.getInt("snake_high_score", 0);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyEvent(e.getKeyCode());
            }
        });
    }

    public void startGame() {
        resetGameData();
        if (renderTimer != null) renderTimer.stop();
        lastTickNanos = System.nanoTime();
        renderTimer = new Timer(16, this); // ~60 FPS render/logic driver
        renderTimer.start();
    }

    private void handleKeyEvent(int keyCode) {
        if (keyCode == KeyEvent.VK_SPACE) {
            if (gameOver) {
                resetGameData();
                gameOver = false;
            }
            gameStarted = true;
        }

        if (keyCode == KeyEvent.VK_P && gameStarted && !gameOver) {
            paused = !paused;
        }

        if (!gameOver && !paused) {
            switch (keyCode) {
                case KeyEvent.VK_UP -> { if (direction != Direction.DOWN) newDirection = Direction.UP; }
                case KeyEvent.VK_DOWN -> { if (direction != Direction.UP) newDirection = Direction.DOWN; }
                case KeyEvent.VK_LEFT -> { if (direction != Direction.RIGHT) newDirection = Direction.LEFT; }
                case KeyEvent.VK_RIGHT -> { if (direction != Direction.LEFT) newDirection = Direction.RIGHT; }
            }
        }
    }

    private void resetGameData() {
        snake.clear();
        snake.add(new GamePoint(cellSize * 5, cellSize * 5));
        snake.add(new GamePoint(cellSize * 4, cellSize * 5));
        prevSnake = new ArrayList<>(snake);
        generateFood();
        bonusFood = null;
        direction = Direction.RIGHT;
        newDirection = Direction.RIGHT;
        delay = 140;
        score = 0;
        comboCount = 1;
        foodEatenCount = 0;
        particles.clear();
        shakeMagnitude = 0;
        flashAlpha = 0;
        paused = false;
        accumulatorMs = 0;
    }

    private void generateFood() {
        do {
            food = new GamePoint(random.nextInt(width / cellSize) * cellSize,
                                random.nextInt(height / cellSize) * cellSize);
        } while (snake.contains(food));
    }

    private void maybeSpawnBonus() {
        if (bonusFood == null && foodEatenCount > 0 && foodEatenCount % 4 == 0) {
            GamePoint candidate;
            do {
                candidate = new GamePoint(random.nextInt(width / cellSize) * cellSize,
                        random.nextInt(height / cellSize) * cellSize);
            } while (snake.contains(candidate) || candidate.equals(food));
            bonusFood = candidate;
            bonusSpawnTime = System.currentTimeMillis();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Ambient gradient backdrop
        g2d.setPaint(new GradientPaint(0, 0, COLOR_BG_TOP, 0, height, COLOR_BG_BOTTOM));
        g2d.fillRect(0, 0, width, height);

        double shakeX = shakeMagnitude > 0 ? (random.nextDouble() - 0.5) * shakeMagnitude : 0;
        double shakeY = shakeMagnitude > 0 ? (random.nextDouble() - 0.5) * shakeMagnitude : 0;
        g2d.translate(shakeX, shakeY);

        drawGrid(g2d);

        if (!gameStarted) {
            drawOverlayMessage(g2d, "S N A K E //", "PRESS SPACE TO INITIALIZE", COLOR_CYAN);
        } else {
            drawFood(g2d);
            drawBonusFood(g2d);
            drawSnake(g2d);
            drawParticles(g2d);
            drawHud(g2d);

            if (paused) {
                drawOverlayMessage(g2d, "PAUSED", "PRESS P TO RESUME", COLOR_VIOLET);
            }
            if (gameOver) {
                drawOverlayMessage(g2d, "SYSTEM CRASH", "SCORE " + score + "   //   PRESS SPACE TO REBOOT", COLOR_MAGENTA);
            }
        }

        g2d.translate(-shakeX, -shakeY);

        if (flashAlpha > 0) {
            g2d.setColor(new Color(255, 0, 60, (int) (flashAlpha * 140)));
            g2d.fillRect(0, 0, width, height);
        }
    }

    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(COLOR_GRID);
        for (int i = 0; i < width; i += cellSize) g2d.drawLine(i, 0, i, height);
        for (int i = 0; i < height; i += cellSize) g2d.drawLine(0, i, width, i);
    }

    private void drawFood(Graphics2D g2d) {
        double pulse = 0.5 + 0.5 * Math.sin(globalTimeMs / 180.0);
        int glowSize = (int) (cellSize + pulse * 6);
        int gx = food.x() + cellSize / 2 - glowSize / 2;
        int gy = food.y() + cellSize / 2 - glowSize / 2;

        g2d.setColor(new Color(COLOR_FOOD.getRed(), COLOR_FOOD.getGreen(), COLOR_FOOD.getBlue(), 60));
        g2d.fill(new Ellipse2D.Double(gx, gy, glowSize, glowSize));

        g2d.setColor(COLOR_FOOD);
        g2d.fillOval(food.x() + 4, food.y() + 4, cellSize - 8, cellSize - 8);
    }

    private void drawBonusFood(Graphics2D g2d) {
        if (bonusFood == null) return;
        long elapsed = System.currentTimeMillis() - bonusSpawnTime;
        if (elapsed > BONUS_LIFETIME_MS) {
            bonusFood = null;
            return;
        }
        double lifeFrac = 1.0 - (double) elapsed / BONUS_LIFETIME_MS;
        double pulse = 0.5 + 0.5 * Math.sin(globalTimeMs / 90.0);
        int glowSize = (int) (cellSize + 10 + pulse * 8);
        int gx = bonusFood.x() + cellSize / 2 - glowSize / 2;
        int gy = bonusFood.y() + cellSize / 2 - glowSize / 2;

        Composite old = g2d.getComposite();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.max(0.15, lifeFrac)));
        g2d.setColor(new Color(COLOR_BONUS.getRed(), COLOR_BONUS.getGreen(), COLOR_BONUS.getBlue(), 70));
        g2d.fill(new Ellipse2D.Double(gx, gy, glowSize, glowSize));

        g2d.setColor(COLOR_BONUS);
        drawStar(g2d, bonusFood.x() + cellSize / 2.0, bonusFood.y() + cellSize / 2.0, cellSize * 0.5);
        g2d.setComposite(old);
    }

    private void drawStar(Graphics2D g2d, double cx, double cy, double radius) {
        Path2D star = new Path2D.Double();
        int points = 5;
        for (int i = 0; i < points * 2; i++) {
            double r = (i % 2 == 0) ? radius : radius * 0.45;
            double angle = Math.PI / points * i - Math.PI / 2;
            double x = cx + Math.cos(angle) * r;
            double y = cy + Math.sin(angle) * r;
            if (i == 0) star.moveTo(x, y); else star.lineTo(x, y);
        }
        star.closePath();
        g2d.fill(star);
    }

    private void drawSnake(Graphics2D g2d) {
        double alpha = Math.min(1.0, accumulatorMs / delay);
        int n = snake.size();
        boolean interpolatable = prevSnake.size() == n;

        for (int i = n - 1; i >= 0; i--) {
            GamePoint cur = snake.get(i);
            double px = cur.x(), py = cur.y();
            if (interpolatable) {
                GamePoint prev = prevSnake.get(i);
                px = prev.x() + (cur.x() - prev.x()) * alpha;
                py = prev.y() + (cur.y() - prev.y()) * alpha;
            }

            if (i == 0) {
                g2d.setColor(COLOR_CYAN);
                g2d.fill(new RoundRectangle2D.Double(px, py, cellSize, cellSize, 15, 15));
                drawEyes(g2d, px, py);
            } else {
                float t = (float) i / Math.max(1, n - 1);
                int r = (int) (COLOR_MAGENTA.getRed() + (COLOR_VIOLET.getRed() - COLOR_MAGENTA.getRed()) * t);
                int gr = (int) (COLOR_MAGENTA.getGreen() + (COLOR_VIOLET.getGreen() - COLOR_MAGENTA.getGreen()) * t);
                int b = (int) (COLOR_MAGENTA.getBlue() + (COLOR_VIOLET.getBlue() - COLOR_MAGENTA.getBlue()) * t);
                float alphaFade = Math.max(0.35f, 1.0f - t * 0.5f);
                g2d.setColor(new Color(r, gr, b, (int) (alphaFade * 255)));
                g2d.fill(new RoundRectangle2D.Double(px + 2, py + 2, cellSize - 4, cellSize - 4, 10, 10));
            }
        }
    }

    private void drawEyes(Graphics2D g2d, double x, double y) {
        g2d.setColor(new Color(5, 15, 20));
        int eyeSize = 5;
        if (direction == Direction.RIGHT || direction == Direction.LEFT) {
            g2d.fillOval((int) x + cellSize / 2, (int) y + 5, eyeSize, eyeSize);
            g2d.fillOval((int) x + cellSize / 2, (int) y + cellSize - 10, eyeSize, eyeSize);
        } else {
            g2d.fillOval((int) x + 5, (int) y + cellSize / 2, eyeSize, eyeSize);
            g2d.fillOval((int) x + cellSize - 10, (int) y + cellSize / 2, eyeSize, eyeSize);
        }
    }

    private void drawParticles(Graphics2D g2d) {
        for (Particle p : particles) {
            float alpha = Math.max(0f, (float) (p.life / p.maxLife));
            g2d.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), (int) (alpha * 255)));
            g2d.fill(new Ellipse2D.Double(p.x - p.size / 2, p.y - p.size / 2, p.size, p.size));
        }
    }

    private void drawHud(Graphics2D g2d) {
        g2d.setFont(new Font("Consolas", Font.BOLD, 20));
        drawGlowText(g2d, "SCORE " + score, 16, 28, COLOR_CYAN);
        drawGlowText(g2d, "HI " + Math.max(highScore, score), width - 150, 28, COLOR_MAGENTA);

        if (comboCount > 1 && System.currentTimeMillis() - lastEatTime < COMBO_WINDOW_MS) {
            g2d.setFont(new Font("Consolas", Font.BOLD, 16));
            drawGlowText(g2d, "COMBO x" + comboCount, width / 2 - 55, 28, COLOR_BONUS);
        }
    }

    private void drawGlowText(Graphics2D g2d, String text, int x, int y, Color color) {
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
        g2d.drawString(text, x - 1, y);
        g2d.drawString(text, x + 1, y);
        g2d.drawString(text, x, y - 1);
        g2d.drawString(text, x, y + 1);
        g2d.setColor(COLOR_TEXT);
        g2d.drawString(text, x, y);
    }

    private void drawOverlayMessage(Graphics2D g2d, String title, String subtitle, Color glow) {
        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.fillRect(0, 0, width, height);

        g2d.setFont(new Font("Consolas", Font.BOLD, 34));
        FontMetrics fmTitle = g2d.getFontMetrics();
        int titleX = (width - fmTitle.stringWidth(title)) / 2;
        int titleY = height / 2 - 20;
        drawGlowText(g2d, title, titleX, titleY, glow);

        g2d.setFont(new Font("Consolas", Font.PLAIN, 16));
        FontMetrics fmSub = g2d.getFontMetrics();
        int subX = (width - fmSub.stringWidth(subtitle)) / 2;
        int subY = titleY + 40;
        drawGlowText(g2d, subtitle, subX, subY, COLOR_TEXT);
    }

    private void spawnEatParticles(GamePoint at, Color color) {
        for (int i = 0; i < 16; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 1.0 + random.nextDouble() * 2.5;
            particles.add(new Particle(
                    at.x() + cellSize / 2.0, at.y() + cellSize / 2.0,
                    Math.cos(angle) * speed, Math.sin(angle) * speed,
                    350 + random.nextInt(250), color, 3 + random.nextDouble() * 4));
        }
    }

    private void move() {
        direction = newDirection;
        GamePoint head = snake.get(0);
        GamePoint newHead = switch (direction) {
            case UP -> new GamePoint(head.x, head.y - cellSize);
            case DOWN -> new GamePoint(head.x, head.y + cellSize);
            case LEFT -> new GamePoint(head.x - cellSize, head.y);
            case RIGHT -> new GamePoint(head.x + cellSize, head.y);
        };

        prevSnake = new ArrayList<>(snake);

        if (newHead.equals(food)) {
            snake.add(0, newHead);
            registerEat(COLOR_FOOD, 1);
            generateFood();
            foodEatenCount++;
            maybeSpawnBonus();
            if (delay > 60) {
                delay -= 2;
            }
        } else if (bonusFood != null && newHead.equals(bonusFood)) {
            snake.add(0, newHead);
            registerEat(COLOR_BONUS, 5);
            bonusFood = null;
        } else if (isCollision(newHead)) {
            triggerGameOver();
            prevSnake = new ArrayList<>(snake);
        } else {
            snake.add(0, newHead);
            snake.remove(snake.size() - 1);
        }
    }

    private void registerEat(Color color, int basePoints) {
        long now = System.currentTimeMillis();
        if (now - lastEatTime < COMBO_WINDOW_MS) {
            comboCount = Math.min(9, comboCount + 1);
        } else {
            comboCount = 1;
        }
        lastEatTime = now;
        score += basePoints * comboCount;
        spawnEatParticles(snake.get(0), color);
    }

    private void triggerGameOver() {
        gameOver = true;
        shakeMagnitude = 10;
        flashAlpha = 1.0;
        if (score > highScore) {
            highScore = score;
            prefs.putInt("snake_high_score", highScore);
        }
    }

    private boolean isCollision(GamePoint head) {
        return head.x < 0 || head.x >= width || head.y < 0 || head.y >= height || snake.contains(head);
    }

    private void updateEffects(double dtMs) {
        globalTimeMs += dtMs;

        if (shakeMagnitude > 0) {
            shakeMagnitude = Math.max(0, shakeMagnitude - dtMs * 0.03);
        }
        if (flashAlpha > 0) {
            flashAlpha = Math.max(0, flashAlpha - dtMs * 0.003);
        }

        List<Particle> dead = new ArrayList<>();
        for (Particle p : particles) {
            p.x += p.vx;
            p.y += p.vy;
            p.vx *= 0.96;
            p.vy *= 0.96;
            p.life -= dtMs;
            if (p.life <= 0) dead.add(p);
        }
        particles.removeAll(dead);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double dtMs = (now - lastTickNanos) / 1_000_000.0;
        lastTickNanos = now;
        dtMs = Math.min(dtMs, 50); // clamp for tab-switch hiccups

        updateEffects(dtMs);

        if (gameStarted && !gameOver && !paused) {
            accumulatorMs += dtMs;
            while (accumulatorMs >= delay && !gameOver) {
                move();
                accumulatorMs -= delay;
            }
        }
        repaint();
    }

    private static class Particle {
        double x, y, vx, vy, life, maxLife, size;
        Color color;
        Particle(double x, double y, double vx, double vy, double life, Color color, double size) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.life = life; this.maxLife = life; this.color = color; this.size = size;
        }
    }

    private record GamePoint(int x, int y) {}
    private enum Direction { UP, DOWN, RIGHT, LEFT }
}