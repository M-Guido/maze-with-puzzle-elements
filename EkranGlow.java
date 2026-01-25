import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class EkranGlow {
    public void pokazMenu() {
        JFrame menuFrame = new JFrame("Labirynt - Menu");
        menuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        menuFrame.setSize(1280, 1024);

        JPanel mainPanel = createBackgroundPanel();

        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(100, 50, 30, 50));

        JLabel title = new JLabel("LABIRYNT");
        title.setFont(new Font("Comic Sans MS", Font.BOLD, 80));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        MenuButton startBtn = new MenuButton("ROZPOCZNIJ GRĘ");
        MenuButton zasadyBtn = new MenuButton("ZASADY GRY");
        MenuButton wordleBtn = new MenuButton("MINIGRA: WORDLE");
        MenuButton wyjscieBtn = new MenuButton("WYJŚCIE");
        MenuButton Wynikibtn = new MenuButton("TABELA WYNIKÓW");

        startBtn.addActionListener(e -> { menuFrame.dispose(); pokazWyborPoziomu(); });
        zasadyBtn.addActionListener(e -> { menuFrame.dispose(); new Zasady().pokazOknoZasad(); });
        wordleBtn.addActionListener(e -> { menuFrame.dispose(); new Wordle().pokazOknoWpisywania(); });
        wyjscieBtn.addActionListener(e -> System.exit(0));

        Wynikibtn.addActionListener(e -> {
            List<String> lista = Wynik.pobierzWyniki();
            StringBuilder sb = new StringBuilder("--- NAJLEPSZE CZASY ---\n\n");
            int i = 1;
            for (String s : lista) {
                if (i > 10) break;
                String[] dane = s.split(";");
                if (dane.length >= 2) {
                    sb.append(i).append(". ").append(dane[0]).append(" - ");
                    sb.append(dane[1]).append("s");
                    if (dane.length >= 3) {
                        sb.append(" [").append(dane[2]).append("]");
                    }
                    sb.append("\n");
                }
                i++;
            }
            if (lista.isEmpty()) {
                sb.append("Brak wyników. Zagraj i bądź pierwszy!");
            }
            JOptionPane.showMessageDialog(null, sb.toString(), "Ranking", JOptionPane.INFORMATION_MESSAGE);
        });

        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(80));
        mainPanel.add(startBtn);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(zasadyBtn);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(wordleBtn);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(wyjscieBtn);

        menuFrame.add(mainPanel);
        menuFrame.setLocationRelativeTo(null);
        menuFrame.setResizable(false);
        menuFrame.setVisible(true);

        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(Wynikibtn);
    }

    private class MenuButton extends JButton {
        private final String baseText;
        private boolean isHovered = false;

        public MenuButton(String text) {
            this.baseText = text;

            this.setText("");
            this.setFocusPainted(false);
            this.setBorderPainted(false);
            this.setContentAreaFilled(false);
            this.setOpaque(false);

            Dimension size = new Dimension(450, 70);
            this.setMaximumSize(size);
            this.setPreferredSize(size);
            this.setMinimumSize(size);
            this.setAlignmentX(Component.CENTER_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (isHovered) {
                g2.setColor(new Color(255, 255, 255, 60));
            } else {
                g2.setColor(new Color(255, 255, 255, 30));
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 20));

            String textToDraw = isHovered ? "> " + baseText + " <" : baseText;

            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(textToDraw)) / 2;
            int ty = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();

            g2.drawString(textToDraw, tx, ty);
            g2.dispose();
        }
    }
    public void pokazWyborPoziomu() {
        JFrame poziomFrame = new JFrame("Wybór poziomu:");
        poziomFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        poziomFrame.setSize(1280, 1024);

        JPanel panel = createBackgroundPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(100, 50, 100, 50));

        JLabel label = new JLabel("WYBIERZ ETAP");
        label.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        MenuButton level1Btn = new MenuButton("POZIOM 1");
        MenuButton level2Btn = new MenuButton("POZIOM 2");
        MenuButton powrutBtn = new MenuButton("POWRÓT");

        level1Btn.addActionListener(e -> {
            String nick = JOptionPane.showInputDialog(null, "Wpisz swój nick:", "Nowy Gracz", JOptionPane.QUESTION_MESSAGE);
            if (nick != null && !nick.trim().isEmpty()) {
                poziomFrame.dispose();
                new Labirynt().granko(0, nick);
            }
        });
        level2Btn.addActionListener(e -> {
            String nick = JOptionPane.showInputDialog(null, "Wpisz swój nick:", "Nowy Gracz", JOptionPane.QUESTION_MESSAGE);
            if (nick != null && !nick.trim().isEmpty()) {
                poziomFrame.dispose();
                new Labirynt().granko(1, nick);
            }
        });
        powrutBtn.addActionListener(e -> {poziomFrame.dispose();pokazMenu();});

        panel.add(label);
        panel.add(Box.createVerticalStrut(50));
        panel.add(level1Btn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(level2Btn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(powrutBtn);

        poziomFrame.add(panel);
        poziomFrame.setLocationRelativeTo(null);
        poziomFrame.setVisible(true);
    }

    private JPanel createBackgroundPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Image bgImage = new ImageIcon("tlo_labirynt.png").getImage();
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                if (bgImage != null) {
                    g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    g2d.setColor(new Color(0, 0, 0, 120)); // Przyciemnienie dla czytelności
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
                g2d.dispose();
            }
        };
    }
}
