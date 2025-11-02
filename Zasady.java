import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Zasady {
    public void pokazOknoZasad(){
        JFrame frame = new JFrame("Zasady gry Labirynt");
        frame.setFont(new Font("Comic Sans MS", Font.BOLD, 12));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1280, 1024);

        JPanel panel = new JPanel();
        panel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Zasady gry Labirynt", SwingConstants.CENTER);
        title.setFont(new Font("Comic Sans MS", Font.BOLD, 20));

        JTextArea textArea = new JTextArea(
                "Zasady gry: \n\n" + "Twoim głównym zdaniem jest przejść labirynt, jednak na trasie labiryntu spotkasz" +
                        " 3 zadania do wykonania:\n\n" +
                        "1. Gra Wordle:\n " +
                        "Masz 6 prób, aby odgadnąć ukryte słowo\n" +
                        "Po każdej próbie litery mogą zmienić kolor:\n" +
                        "zielony – litera jest na właściwym miejscu,\n" +
                        "żółty – litera występuje, ale w innym miejscu,\n" +
                        "szary – litery nie ma w słowie.\n\n"+
                        "2. Zadania matematyczne: \n" +
                        "Dostaniesz zadania matematyczne do rozwiązania. Jest tylko jedna odpowiedź poprawna, wynik należy wpisać w rubryke.\n\n" +
                        "3. Pytania z wiedzy ogólnej: \n" +
                        "Dostaniesz pytanie z wiedzy ogólnej np. geografii. Należy wpisać w rubryke poprawną odpowiedź, przykładowe pytanie:\n" +
                        "Jaka jest stolica Hiszpanii?" +
                        "Powodzenia!"

        );

        textArea.setEditable(false);
        textArea.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        JButton backButton = new JButton("Powrót do menu");

        backButton.addActionListener(e -> {
            frame.dispose();
            new EkranGlow().pokazMenu();
        });

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(backButton, BorderLayout.SOUTH);

        frame.add(panel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
