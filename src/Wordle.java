import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Wordle {

    private final GamePanel gamePanel;

    private static final int WORD_LEN = 5;
    private static final int MAX_TRIES = 5;

    private static final List<String> BASE = List.of(
            "wicin","rower", "domek", "magik", "kubek", "ekran",
            "obraz", "kabel", "potok", "trawa", "niebo",
            "klucz", "drzwi", "strop", "brama", "zegar",
            "szafa", "lampa", "wzrok", "piach", "skala",
            "wilki", "kotek", "rybka", "konik", "kwiat",
            "pixel", "linux", "czips", "pauza", "start",
            "wynik", "level", "bitwa", "pomoc", "haslo",
            "karta", "bluza", "kreda", "biuro", "ocean"
    );

    private static final List<String> bag = new ArrayList<>();
    private static int bagIndex = 0;

    private final JLabel[][] cells = new JLabel[MAX_TRIES][WORD_LEN];
    private int attempt = 0;
    private boolean finished = false;

    public Wordle() {
        this.gamePanel = null;
    }

    public Wordle(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }

    public void pokazOknoWpisywania() {
        JFrame frame = new JFrame("Wordle");
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel lbl = new JLabel("Podaj słowo (5 liter), próby: " + MAX_TRIES);
        JTextField tf = new JTextField(12);
        JButton add = new JButton("Sprawdź");
        JButton back = new JButton("Powrót do menu");

        input.add(lbl);
        input.add(tf);
        input.add(add);

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                back.doClick();
            }
        });

        JPanel grid = new JPanel(new GridLayout(MAX_TRIES, WORD_LEN, 10, 10));
        grid.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (int r = 0; r < MAX_TRIES; r++) {
            for (int c = 0; c < WORD_LEN; c++) {
                JLabel cell = new JLabel("", SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setBackground(new Color(30, 30, 30));
                cell.setForeground(Color.WHITE);
                cell.setFont(new Font("Monospaced", Font.BOLD, 42));
                cell.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 3));
                cells[r][c] = cell;
                grid.add(cell);
            }
        }

        final String answer = nextSecret();
        final char[] answerChars = answer.toCharArray();

        Runnable submit = () -> {
            if (finished) return;

            String guess = tf.getText().trim().toUpperCase();

            if (guess.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Nie wpisano żadnego słowa!");
                tf.requestFocusInWindow();
                return;
            }
            if (guess.length() != WORD_LEN) {
                JOptionPane.showMessageDialog(frame, "Słowo musi mieć dokładnie 5 liter!");
                tf.requestFocusInWindow();
                return;
            }
            if (attempt >= MAX_TRIES) {
                return;
            }
            char[] g = guess.toCharArray();
            boolean[] exact = new boolean[WORD_LEN];
            int[] counts = new int[26];

            for (int i = 0; i < WORD_LEN; i++) {
                if (g[i] == answerChars[i]) {
                    exact[i] = true;
                } else {
                    int idx = sIndex(answerChars[i]);
                    if (idx >= 0) counts[idx]++;
                }
            }

            for (int i = 0; i < WORD_LEN; i++) {
                JLabel cell = cells[attempt][i];
                cell.setText(String.valueOf(g[i]));

                if (exact[i]) {
                    cell.setBackground(new Color(0, 150, 0));
                    cell.setForeground(Color.WHITE);
                } else {
                    int idx = sIndex(g[i]);
                    if (idx >= 0 && counts[idx] > 0) {
                        cell.setBackground(new Color(255, 180, 0));
                        cell.setForeground(Color.BLACK);
                        counts[idx]--;
                    } else {
                        cell.setBackground(Color.DARK_GRAY);
                        cell.setForeground(Color.WHITE);
                    }
                }
            }

            attempt++;
            tf.setText("");
            tf.requestFocusInWindow();

            if (guess.equals(answer)) {
                finished = true;
                JOptionPane.showMessageDialog(frame, "Gratulacje, zgadłeś słowo!");
                frame.dispose();

                if (gamePanel != null) {
                    gamePanel.onWordleSolved();
                } else {
                    new EkranGlow().pokazMenu();
                }
                return;
            }

            if (attempt >= MAX_TRIES) {
                finished = true;
                JOptionPane.showMessageDialog(frame, "Koniec prób! Hasło to: " + answer);
                frame.dispose();

                if (gamePanel != null) {
                    gamePanel.onPuzzleClosed();
                } else {
                    new EkranGlow().pokazMenu();
                }
            }
        };

        add.addActionListener(e -> submit.run());
        tf.addActionListener(e -> add.doClick());

        back.addActionListener(e -> {
            frame.dispose();
            if (gamePanel == null) {
                new EkranGlow().pokazMenu();
            } else {
                gamePanel.onPuzzleClosed();
            }
        });

        root.add(input, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        root.add(back, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setSize(750, 1000);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        SwingUtilities.invokeLater(tf::requestFocusInWindow);
    }
    private static synchronized String nextSecret() {
        if (bag.isEmpty() || bagIndex >= bag.size()) {
            bag.clear();
            for (String s : BASE) {
                if (s != null && s.trim().length() == WORD_LEN) {
                    bag.add(s.trim().toUpperCase());
                }
            }
            if (bag.isEmpty()) return "ROWER";
            Collections.shuffle(bag);
            bagIndex = 0;
        }
        return bag.get(bagIndex++);
    }

    private static int sIndex(char c) {
        c = Character.toUpperCase(c);
        if (c >= 'A' && c <= 'Z') return c - 'A';
        return -1;
    }
}
