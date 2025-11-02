import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Labirynt {
    public void granko() {
        JFrame labframe = new JFrame("Giera");
        labframe.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        labframe.setSize(1280, 1024);
        labframe.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(30, 50, 30, 50));

        JLabel title = new JLabel("Labirynt", SwingConstants.CENTER);
        title.setFont(new Font("Comic Sans MS", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);

        labframe.add(panel, BorderLayout.CENTER);
        labframe.setLocationRelativeTo(null);
        labframe.setResizable(false);
        labframe.setVisible(true);

        GamePanel gp = new GamePanel();
        labframe.add(gp);
        gp.requestFocusInWindow();
        
    }
}
