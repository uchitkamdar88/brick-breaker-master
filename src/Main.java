import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            JFrame frame = new JFrame("Brick Breaker Master");

            // Game panel
            GameGui gamePanel = new GameGui();
            gamePanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            // Better layout handling
            frame.setLayout(new BorderLayout());
            frame.add(gamePanel, BorderLayout.CENTER);

            // Window config
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 650);
            frame.setMinimumSize(new Dimension(800, 600));
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);

            // Optional: App icon (add icon.png in your project root)
            try {
                Image icon = Toolkit.getDefaultToolkit().getImage("icon.png");
                frame.setIconImage(icon);
            } catch (Exception ignored) {}

            frame.setVisible(true);

            // Important: reliable focus (fixes random key issues)
            SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
        });
    }
}