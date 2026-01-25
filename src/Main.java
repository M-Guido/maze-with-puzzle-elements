import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EkranGlow ekran = new EkranGlow();
            ekran.pokazMenu();
        });
    }
}
