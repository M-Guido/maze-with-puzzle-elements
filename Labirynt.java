import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Labirynt {
    public void granko(int levelIndex, String nick) {
        JFrame labframe = new JFrame("Giera");
        labframe.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        labframe.setSize(1280, 1024);
        labframe.setLayout(new BorderLayout());


        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("Labirynt");
        title.setFont(new Font("Comic Sans MS", Font.BOLD, 24));

        JLabel timeLabel = new JLabel("Czas: 00:00");
        timeLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        timeLabel.setBorder(new EmptyBorder(0, 50, 0, 0)); // Odstęp od tytułu

        JButton backToMenu = new JButton("Powrót do menu");
        backToMenu.setFont(new Font("Comic Sans MS", Font.BOLD, 14));

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(timeLabel, BorderLayout.CENTER); // Czas na środku góry
        topPanel.add(backToMenu, BorderLayout.EAST);

        labframe.add(topPanel, BorderLayout.NORTH);

        GamePanel gp = new GamePanel(levelIndex);
        gp.setPlayerNick(nick);
        labframe.add(gp, BorderLayout.CENTER);


        Timer guiTimer = new Timer(500, e -> {
            timeLabel.setText("Czas: " + gp.getFormattedTime());
        });
        guiTimer.start();

        labframe.setLocationRelativeTo(null);
        labframe.setResizable(false);
        labframe.setVisible(true);

        SwingUtilities.invokeLater(gp::requestFocusInWindow);

        backToMenu.addActionListener(e -> {
            labframe.dispose();
            new EkranGlow().pokazMenu();
        });
    }
}
