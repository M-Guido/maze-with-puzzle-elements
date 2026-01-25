import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pytania {

    private final GamePanel gamePanel;

    private static final List<Question> BASE = List.of(
            new Question("Plastikowa lub metalowa osłonka końca sznurówki:", "Aglet", "Skuwka", "Nit", 'A'),
            new Question("Zagłębienie pod nosem, nad górną wargą to:", "Rynienka", "Philtrum", "Fossa", 'B'),
            new Question("Który pierwiastek jako jedyny jest w temperaturze pokojowej cieczą?", "Rtęć", "Brom", "Gal", 'A'),
            new Question("W którym roku miała miejsce bitwa pod Grunwaldem?", "1385", "1410", "1492", 'B'),
            new Question("Które państwo ma najwięcej wysp na świecie?", "Grecja", "Indonezja", "Szwecja", 'C'),
            new Question("Jak nazywa się kropka nad literą 'i' oraz 'j'?", "Tytuł", "Tarcza", "Tilde", 'A'),
            new Question("Najgłębsze miejsce na Ziemi to Rów:", "Mariański", "Tonga", "Portorykański", 'A'),
            new Question("Który organ ludzkiego ciała potrafi się regenerować?", "Serce", "Trzustka", "Wątroba", 'C'),
            new Question("Jednostka natężenia prądu elektrycznego to:", "Wolt", "Amper", "Om", 'B'),
            new Question("Który ocean jest największy?", "Atlantycki", "Indyjski", "Spokojny", 'C')
    );

    private static final List<Question> bag = new ArrayList<>();
    private static int bagIndex = 0;

    public Pytania() {
        this.gamePanel = null;
    }

    public Pytania(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }

    public void pokazOknoPytan() {
        JFrame frame = new JFrame("Pytania - ABC");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                gamePanel.onPuzzleClosed();
            }
        });

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        Question q = nextQuestion();

        JLabel questionLbl = new JLabel(q.question, SwingConstants.CENTER);
        questionLbl.setFont(new Font("Comic Sans MS", Font.BOLD, 24));

        JPanel tiles = new JPanel(new GridLayout(1, 3, 12, 0));
        JPanel tileA = makeTile("A", q.a);
        JPanel tileB = makeTile("B", q.b);
        JPanel tileC = makeTile("C", q.c);

        tiles.add(tileA);
        tiles.add(tileB);
        tiles.add(tileC);

        RunnableAnswer check = (char ans, JPanel clickedTile) -> {
            if (ans == q.correct) {
                clickedTile.setBackground(new Color(40, 160, 40)); // Zielony
                JOptionPane.showMessageDialog(frame, "Poprawny wynik! Przejście odblokowane.");

                frame.dispose();
                for (Component c : tiles.getComponents()) {
                    for (java.awt.event.MouseListener ml : c.getMouseListeners()) {
                        c.removeMouseListener(ml);
                    }
                }

                Timer timer = new Timer(800, e -> {
                    frame.dispose(); // Zamyka okno
                    if (gamePanel != null) {
                        gamePanel.onWordleSolved();
                    } else {
                        new EkranGlow().pokazMenu();
                    }
                });
                timer.setRepeats(false);
                timer.start();

            } else {
                clickedTile.setBackground(new Color(180, 40, 40)); // Czerwony
                JOptionPane.showMessageDialog(frame, "Błędny wynik! Spróbuj inne zadanie.", "Błąd", JOptionPane.ERROR_MESSAGE);
                frame.dispose();
                new matma(gamePanel).pokazOknoPytan();
            }
        };

        installClick(tileA, 'A', check);
        installClick(tileB, 'B', check);
        installClick(tileC, 'C', check);

        JButton back = new JButton("Powrót");
        back.addActionListener(e -> {
            frame.dispose();
            if (gamePanel != null) {
                gamePanel.onPuzzleClosed();
            } else {
                new EkranGlow().pokazMenu();
            }
        });

        root.add(questionLbl, BorderLayout.NORTH);
        root.add(tiles, BorderLayout.CENTER);
        root.add(back, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setSize(900, 500);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel makeTile(String letter, String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80), 3));
        p.setBackground(new Color(45, 45, 45));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel l1 = new JLabel(letter, SwingConstants.CENTER);
        l1.setFont(new Font("Comic Sans MS", Font.BOLD, 32));
        l1.setForeground(Color.WHITE);

        JLabel l2 = new JLabel("<html><center>" + text + "</center></html>", SwingConstants.CENTER);
        l2.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        l2.setForeground(Color.WHITE);

        p.add(l1, BorderLayout.NORTH);
        p.add(l2, BorderLayout.CENTER);
        return p;
    }

    private void installClick(JPanel tile, char ans, RunnableAnswer check) {
        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                check.run(ans, tile);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                tile.setBackground(new Color(60, 60, 60));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                tile.setBackground(new Color(45, 45, 45));
            }
        });
    }

    private static synchronized Question nextQuestion() {
        if (bag.isEmpty() || bagIndex >= bag.size()) {
            bag.clear();
            bag.addAll(BASE);
            Collections.shuffle(bag);
            bagIndex = 0;
        }
        return bag.get(bagIndex++);
    }

    private static class Question {
        final String question, a, b, c;
        final char correct;

        Question(String question, String a, String b, String c, char correct) {
            this.question = question;
            this.a = a;
            this.b = b;
            this.c = c;
            this.correct = correct;
        }
    }

    @FunctionalInterface
    private interface RunnableAnswer {
        void run(char ans, JPanel clickedTile);
    }
}