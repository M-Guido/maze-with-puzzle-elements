import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Wordle {

    public void pokazOknoWpisywania() {
        JFrame frame = new JFrame("Wordle - Wpisywanie słów");
        frame.setFont(new Font("Comic Sans MS", Font.BOLD, 12));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1280, 1024);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel lbl = new JLabel("Podaj słowo:");
        JTextField tf = new JTextField(20);
        JButton add = new JButton("Dodaj");
        JButton back = new JButton("Powrót do menu");

        input.add(lbl);
        input.add(tf);
        input.add(add);

        JTextArea out = new JTextArea(10, 30);
        out.setEditable(false);
        JScrollPane scroll = new JScrollPane(out);

        String odpowiedz = "Rower";

        add.addActionListener(e -> {
            String slowo = tf.getText().trim();
            char[] s = slowo.toCharArray();
            char[] o = odpowiedz.toCharArray();

            if (slowo.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Nie wpisano żadnego słowa!");
                tf.requestFocusInWindow();
                return;
            }
            if(slowo.length()!=5){
                JOptionPane.showMessageDialog(frame, "Tylko słowa jest 5-cio literowe!");
                tf.requestFocusInWindow();
                return;
            }
            for (int i = 0; i < s.length; i++) {
                if (s[i] == o[i]) {
                    out.append("Litera " + s[i] + " jest na właściwym miejscu!\n");
                } else if (slowo.contains(String.valueOf(o[i]))) {
                    out.append("Litera " + s[i] + " jest w słowie, ale w złym miejscu.\n");
                } else {
                    out.append("Litery " + s[i] + " nie ma w słowie.\n");
                }
            }
            out.append(slowo + "\n");
            if(slowo.equals(odpowiedz)){
                out.append("Gratulacje, Zgadłeś możesz przejść dalej!");
                Labirynt lab = new Labirynt();
                lab.granko();
                frame.dispose();
            }
            tf.setText("");
            tf.requestFocusInWindow();
        });

        tf.addActionListener(e -> add.doClick());

        back.addActionListener(e -> {
            frame.dispose();
            new EkranGlow().pokazMenu();
        });

        panel.add(input, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(back, BorderLayout.SOUTH);

        frame.setContentPane(panel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        SwingUtilities.invokeLater(tf::requestFocusInWindow);
    }
}
