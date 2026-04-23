import javax.swing.JFrame;

public class App {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    public static void main(String[] args) {
        // التأكد من تشغيل الواجهة في المسار الصحيح لـ Swing
        javax.swing.SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Pro Snake Edition");
            SnakeGame game = new SnakeGame(WIDTH, HEIGHT);
            
            frame.add(game);
            frame.setResizable(false);
            frame.pack(); // يقوم بضبط حجم النافذة بناءً على حجم JPanel
            
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null); // لفتح اللعبة في منتصف الشاشة
            frame.setVisible(true);
            
            game.startGame();
        });
    }
}