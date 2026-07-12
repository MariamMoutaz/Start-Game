import javax.swing.JFrame;

public class App {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SNAKE // Neon Protocol");
            SnakeGame game = new SnakeGame(WIDTH, HEIGHT);

            frame.add(game);
            frame.setResizable(false);
            frame.pack();

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            game.startGame();
        });
    }
}