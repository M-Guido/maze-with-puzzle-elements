import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

class GamePanel extends JPanel implements KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int MARGIN = 30;
    private static final int SIZE = 30;
    private static final int SPEED = 5;

    private int px = 30;
    private int py = 30;
    private boolean up, down, left, right;

    private Image ludzik;

    private String pozycja = "";

    private boolean gateOpen = false;
    private boolean paused = false;

    // prostokąt bramki (np. pionowa „ściana”)
    private final Rectangle gate = new Rectangle(380, 30, 20, 120); // x,y,w,h

    // do cofania ruchu przy kolizji
    private int prevPx, prevPy;

    GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(30, 30, 30));

        addKeyListener(this);
        setFocusable(true);

        ludzik = new ImageIcon("wicin.png").getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);;

        Timer timer = new Timer(16, e -> tick());
        timer.start();
    }

    private void tick() {
        if (up) py -= SPEED;
        if (down) py += SPEED;
        if (left) px -= SPEED;
        if (right) px += SPEED;

        if (px < MARGIN) px = MARGIN;
        if (py < MARGIN) py = MARGIN;
        if (px + SIZE > getWidth() - MARGIN) px = getWidth() - MARGIN - SIZE;
        if (py + SIZE > getHeight() - MARGIN) py = getHeight() - MARGIN - SIZE;

        pozycja = px + ", " + py;

        if(px == 300 && py== 300){
            Wordle wordle = new Wordle();
            wordle.pokazOknoWpisywania();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setColor(new Color(60, 60, 60));
        g2.fillRect(MARGIN, MARGIN, getWidth() - 2 * MARGIN, getHeight() - 2 * MARGIN);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRect(MARGIN, MARGIN, getWidth() - 2 * MARGIN, getHeight() - 2 * MARGIN);

        if (ludzik != null) {
            g2.drawImage(ludzik, px, py, this);
        }else{
            g2.setColor(new Color(11, 238, 192, 143));
            g2.fillOval(px, py, SIZE, SIZE);
        }

        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        g2.setColor(Color.WHITE);
        g2.drawString(pozycja, 800, 15);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        switch (key) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                up = true;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                down = true;
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                left = true;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                right = true;
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        switch (key) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                up = false;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                down = false;
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                left = false;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                right = false;
                break;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }
}