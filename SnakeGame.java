import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SnakeGame extends JPanel implements ActionListener {

    private final int width;
    private final int height;
    private final int cellSize = 25; // تكبير الحجم قليلاً لمظهر أوضح
    private final Random random = new Random();
    
    private boolean gameStarted = false;
    private boolean gameOver = false;
    private GamePoint food;
    private Timer timer;
    private int delay = 140;

    private Direction direction = Direction.RIGHT;
    private Direction newDirection = Direction.RIGHT;
    private final List<GamePoint> snake = new ArrayList<>();

    // ألوان عصرية (Flat UI Colors)
    private final Color COLOR_BG = new Color(23, 32, 42);
    private final Color COLOR_FOOD = new Color(231, 76, 60);
    private final Color COLOR_SNAKE_HEAD = new Color(46, 204, 113);
    private final Color COLOR_GRID = new Color(255, 255, 255, 15);

    public SnakeGame(final int width, final int height) {
        this.width = width;
        this.height = height;
        setPreferredSize(new Dimension(width, height));
        setBackground(COLOR_BG);
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyEvent(e.getKeyCode());
            }
        });
    }

    public void startGame() {
        resetGameData();
        if (timer != null) timer.stop();
        timer = new Timer(delay, this);
        timer.start();
    }

    private void handleKeyEvent(int keyCode) {
        if (keyCode == KeyEvent.VK_SPACE) {
            if (gameOver) {
                resetGameData();
                gameOver = false;
            }
            gameStarted = true;
        }

        if (!gameOver) {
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
        // بدء الثعبان في المنتصف
        snake.add(new GamePoint(cellSize * 5, cellSize * 5));
        snake.add(new GamePoint(cellSize * 4, cellSize * 5));
        generateFood();
        direction = Direction.RIGHT;
        newDirection = Direction.RIGHT;
        delay = 140;
    }

    private void generateFood() {
        do {
            food = new GamePoint(random.nextInt(width / cellSize) * cellSize,
                                random.nextInt(height / cellSize) * cellSize);
        } while (snake.contains(food));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2d);

        if (!gameStarted) {
            drawOverlayMessage(g2d, "S N A K E\nPress SPACE to Start");
        } else {
            // رسم الطعام بتأثير توهج
            g2d.setColor(COLOR_FOOD);
            g2d.fillOval(food.x() + 4, food.y() + 4, cellSize - 8, cellSize - 8);
            
            // رسم الثعبان
            for (int i = 0; i < snake.size(); i++) {
                GamePoint p = snake.get(i);
                if (i == 0) {
                    g2d.setColor(COLOR_SNAKE_HEAD);
                    g2d.fill(new RoundRectangle2D.Double(p.x(), p.y(), cellSize, cellSize, 15, 15));
                    drawEyes(g2d, p.x(), p.y());
                } else {
                    // تدرج لوني لجسم الثعبان
                    float alpha = Math.max(0.3f, 1.0f - (float) i / (snake.size() + 5));
                    g2d.setColor(new Color(46, 204, 113, (int)(alpha * 255)));
                    g2d.fill(new RoundRectangle2D.Double(p.x() + 2, p.y() + 2, cellSize - 4, cellSize - 4, 10, 10));
                }
            }

            if (gameOver) {
                drawOverlayMessage(g2d, "GAME OVER\nScore: " + (snake.size() - 2) + "\nPress SPACE to Restart");
            }
        }
    }

    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(COLOR_GRID);
        for (int i = 0; i < width; i += cellSize) g2d.drawLine(i, 0, i, height);
        for (int i = 0; i < height; i += cellSize) g2d.drawLine(0, i, width, i);
    }

    private void drawEyes(Graphics2D g2d, int x, int y) {
        g2d.setColor(Color.WHITE);
        int eyeSize = 5;
        if (direction == Direction.RIGHT || direction == Direction.LEFT) {
            g2d.fillOval(x + cellSize/2, y + 5, eyeSize, eyeSize);
            g2d.fillOval(x + cellSize/2, y + cellSize - 10, eyeSize, eyeSize);
        } else {
            g2d.fillOval(x + 5, y + cellSize/2, eyeSize, eyeSize);
            g2d.fillOval(x + cellSize - 10, y + cellSize/2, eyeSize, eyeSize);
        }
    }

    private void drawOverlayMessage(Graphics2D g2d, String message) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 28));
        
        int y = height / 2 - 50;
        for (String line : message.split("\n")) {
            FontMetrics fm = g2d.getFontMetrics();
            int x = (width - fm.stringWidth(line)) / 2;
            g2d.drawString(line, x, y);
            y += fm.getHeight() + 10;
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

        if (newHead.equals(food)) {
            snake.add(0, newHead);
            generateFood();
            if (delay > 60) {
                delay -= 2;
                timer.setDelay(delay);
            }
        } else if (isCollision(newHead)) {
            gameOver = true;
        } else {
            snake.add(0, newHead);
            snake.remove(snake.size() - 1);
        }
    }

    private boolean isCollision(GamePoint head) {
        return head.x < 0 || head.x >= width || head.y < 0 || head.y >= height || snake.contains(head);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameStarted && !gameOver) {
            move();
        }
        repaint();
    }

    private record GamePoint(int x, int y) {}
    private enum Direction { UP, DOWN, RIGHT, LEFT }
}