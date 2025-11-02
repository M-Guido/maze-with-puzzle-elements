import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class EkranGlow {

    public void pokazMenu() {
        JFrame menuFrame = new JFrame("Wordle - Menu");
        menuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        menuFrame.setSize(1280, 1024);
        menuFrame.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(30, 50, 30, 50));

        JLabel title = new JLabel("Labirynt", SwingConstants.CENTER);
        title.setFont(new Font("Comic Sans MS", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startButton = new JButton("Rozpocznij grę");
        JButton zasadyButton = new JButton("Zasady gry");

        Dimension buttonSize = new Dimension(400, 80);
        startButton.setMaximumSize(buttonSize);
        zasadyButton.setMaximumSize(buttonSize);

        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        zasadyButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        startButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        zasadyButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));

        startButton.addActionListener(e -> {
            menuFrame.dispose();
            new Labirynt().granko();
        });

        zasadyButton.addActionListener(e -> {
            menuFrame.dispose();
            new Zasady().pokazOknoZasad();
        });

        panel.add(title);
        panel.add(Box.createVerticalStrut(30));
        panel.add(startButton);
        panel.add(Box.createVerticalStrut(15));
        panel.add(zasadyButton);

        menuFrame.add(panel, BorderLayout.CENTER);
        menuFrame.setLocationRelativeTo(null);
        menuFrame.setResizable(false);
        menuFrame.setVisible(true);
    }
}
