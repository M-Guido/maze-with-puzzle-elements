import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;

class GamePanel extends JPanel implements KeyListener, FocusListener {

    private static final int TILE = 128;
    private static final int PLAYER_PAD = 18;
    private static final double SPEED = 6.0;
    private static final int FPS_DELAY = 10;

    private long startTime;
    private long elapsedTime;
    private boolean gameFinished = false;

    private static final int VISIBLE_RADIUS = 3;
    private int currentLevel = 0;

    private double worldW, worldH;
    private int rows, cols;
    private double camX, camY;
    private double px, py;
    private boolean facingRight = true; // DODANO BRAKUJĄCĄ DEKLARACJĘ

    private boolean[][] doorOpened;
    private boolean[][] discovered;
    private String[] currentMap;

    private boolean showDoorOpenImage = false;
    private Image doorOpenImg;

    private final String[][] LEVELS = {
            {
                    "#############################",
                    "#S      #         #        E#",
                    "### #######D##### # #########",
                    "#     #     #   # M       # #",
                    "# ### # ### # # # ####### # #",
                    "# #   #   #   # #       #   #",
                    "# #M#####Q##### ####### #####",
                    "# #     #     #       #     #",
                    "# ##### # ### ####### ##### #",
                    "#     # #   #     #   #     #",
                    "#####M# ### ##### # ### #####",
                    "#   # #   #     # #   #     #",
                    "# # # ### ##### # ### ##### #",
                    "# # #   #   D   #   #       #",
                    "# ### ##### ##### ### #######",
                    "#           #                #",
                    "#############################"
            },
            {
                    "############################################################",
                    "#S                                                         #",
                    "#  ##########D###############M################Q##########  #",
                    "#  #                   ###### #######                   #  #",
                    "#  #  ### ####### ###########M############ ####### ###  #  #",
                    "#  #  #     # #     #  ###### ##########     # #     #  #  #",
                    "#  #  #     # #  Q  #  ######D############D### ###M###  #  #",
                    "#  #  #     # #     #  ###### ##########     # #     #  #  #",
                    "#  #  ### ### #######  ###### ############ ### ### ###  #  #",
                    "#  #                   ######Q#######                   #  #",
                    "#############D###############D################ ##########  #",
                    "#                                                          #",
                    "#            ##############M###################            #",
                    "#            #                                #            #",
                    "#            #   ##########D##########   #    #            #",
                    "#            #   #                   #   #    #            #",
                    "##############   #   #############   #   ###################",
                    "#                #   #           #   #   #                 #",
                    "#   ##############   #   #####   #   #   ##############    #",
                    "#   #                #     E     #   #                #    #",
                    "#   #   ##############   #####   #   ##############   #    #",
                    "#   #   #                        #                #   #    #",
                    "#   #   #   ######################                #   #    #",
                    "#   #   #                                         #   #    #",
                    "#   #   ###########################################   #    #",
                    "#   #                                                 #    #",
                    "#   ##M##############################################Q#    #",
                    "#                                                         E#",
                    "############################################################"
            }
    };

    private boolean up, down, left, right;
    private int pendingDoorR = -1, pendingDoorC = -1;
    private boolean puzzleOpened = false, paused = false;

    private final Timer timer;
    private Image[] walkFrames;
    private int animationCounter = 0;
    private boolean isMoving = false;
    private int animStep = 0;

    private String Nickgracza;
    public void setPlayerNick(String nick) { this.Nickgracza = nick; }

    public GamePanel(int levelIndex) {

        setFocusable(true);
        addKeyListener(this);
        addFocusListener(this);

        loadLevel(levelIndex);

        int pImgSize = TILE - PLAYER_PAD;


        walkFrames = new Image[5];
        for (int i = 0; i < 5; i++) {
            walkFrames[i] = new ImageIcon("krok_" + i + ".png").getImage().getScaledInstance(pImgSize, pImgSize, Image.SCALE_SMOOTH);
        }
        ImageIcon icon = new ImageIcon("open1.png");
        doorOpenImg = icon.getImage().getScaledInstance(TILE - PLAYER_PAD, TILE - PLAYER_PAD, Image.SCALE_SMOOTH);
        playSound("start.wav");
        timer = new Timer(FPS_DELAY, e -> tick());
        startTime = System.currentTimeMillis();
        timer.start();

    }

    public void loadLevel(int levelIndex) {
        if (levelIndex < 0 || levelIndex >= LEVELS.length) return;
        this.currentLevel = levelIndex;
        this.currentMap = LEVELS[levelIndex];
        this.rows = currentMap.length;
        this.cols = currentMap[0].length();
        this.worldW = cols * TILE;
        this.worldH = rows * TILE;
        this.doorOpened = new boolean[rows][cols];
        this.discovered = new boolean[rows][cols];

        Point s = findChar('S');

        if (s != null) {
            px = s.x * TILE + PLAYER_PAD / 2.0;
            py = s.y * TILE + PLAYER_PAD / 2.0;
        }

        revealAroundPlayer();
        camX = px - 640;
        camY = py - 512;
        repaint();
    }

    private void tick() {
        if (paused || gameFinished) return;
        elapsedTime = System.currentTimeMillis() - startTime;

        isMoving = (up || down || left || right);

        if (isMoving) {
            if (left) facingRight = false;
            if (right) facingRight = true;

            animationCounter++;
            if (animationCounter % 6 == 0) {
                animStep = (animStep + 1) % 4;
            }

        } else {
            // Gdy stoi, zawsze wymuszamy klatkę 0
            animStep = 0;
            animationCounter = 0;
        }

        tryOpenPuzzleWhenPushingDoor();
        if (paused) return;

        double mx = 0, my = 0;
        if (up) my -= SPEED;
        if (down) my += SPEED;
        if (left) mx -= SPEED;
        if (right) mx += SPEED;
        if (mx != 0 && my != 0) { mx *= 0.707; my *= 0.707; }
        if (!collides(getPlayerRectAt(px + mx, py))) px += mx;
        if (!collides(getPlayerRectAt(px, py + my))) py += my;

        revealAroundPlayer();
        checkExit();
        updateCamera();
        repaint();
    }

    private void updateCamera() {
        double targetX = px + (TILE - PLAYER_PAD) / 2.0 - getWidth() / 2.0;
        double targetY = py + (TILE - PLAYER_PAD) / 2.0 - getHeight() / 2.0;

        camX += (targetX - camX) * 0.1;
        camY += (targetY - camY) * 0.1;

        camX = Math.max(0, Math.min(camX, worldW - getWidth()));
        camY = Math.max(0, Math.min(camY, worldH - getHeight()));
    }

    private Rectangle getPlayerRectAt(double nx, double ny) {
        int size = TILE - PLAYER_PAD;
        int margin = 8;
        return new Rectangle((int)nx + margin, (int)ny + margin, size - 2*margin, size - 2*margin);
    }

    private boolean collides(Rectangle rect) {
        if (rect.x < 0 || rect.y < 0 || rect.x + rect.width > worldW || rect.y + rect.height > worldH) return true;

        int startC = rect.x / TILE, endC = (rect.x + rect.width) / TILE;
        int startR = rect.y / TILE, endR = (rect.y + rect.height) / TILE;

        for (int r = startR; r <= endR; r++) {
            for (int c = startC; c <= endC; c++) {
                if (r < 0 || r >= rows || c < 0 || c >= cols) continue;
                char tile = currentMap[r].charAt(c);
                boolean wall = tile == '#';
                boolean door = (tile == 'D' || tile == 'Q' || tile == 'M') && !doorOpened[r][c];
                if (wall || door) return true;
            }
        }
        return false;
    }

    private void checkExit() {
        int pc = (int)(px + (TILE - PLAYER_PAD) / 2.0) / TILE;
        int pr = (int)(py + (TILE - PLAYER_PAD) / 2.0) / TILE;

        if (pr >= 0 && pr < rows && pc >= 0 && pc < cols) {
            if (currentMap[pr].charAt(pc) == 'E' && !gameFinished) {
                gameFinished = true;
                timer.stop();
                long koncowyCzas = elapsedTime / 1000;
                String nazwaPoziomu = (currentLevel == 0) ? "Poziom 1" : "Poziom 2";
                Wynik.zapiszWynik(Nickgracza, koncowyCzas, nazwaPoziomu);
                JOptionPane.showMessageDialog(this, "Gratulacje " + Nickgracza +
                        "!\nUkończyłeś " + nazwaPoziomu + " w czasie: " + koncowyCzas + "s");
                Window topLevelWindow = SwingUtilities.getWindowAncestor(this);
                if (topLevelWindow != null) {
                    topLevelWindow.dispose();
                }
                new EkranGlow().pokazMenu();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(-(int)camX, -(int)camY);

        int c1 = (int)camX / TILE, c2 = ((int)camX + getWidth()) / TILE;
        int r1 = (int)camY / TILE, r2 = ((int)camY + getHeight()) / TILE;

        for (int r = Math.max(0, r1); r <= Math.min(rows-1, r2); r++) {
            for (int c = Math.max(0, c1); c <= Math.min(cols - 1, c2); c++) {
                int tx = c * TILE, ty = r * TILE;
                if (!discovered[r][c]) {
                    g2.setColor(Color.BLACK);
                    g2.fillRect(tx, ty, TILE, TILE);
                    continue;
                }
                char t = currentMap[r].charAt(c);
                g2.setColor(new Color(30, 30, 30));
                g2.fillRect(tx, ty, TILE, TILE);

                if (t == '#') {
                    g2.setColor(new Color(70, 70, 70));
                    g2.fillRect(tx + 2, ty + 2, TILE - 4, TILE - 4);
                } else if ("DQM".indexOf(t) != -1 && !doorOpened[r][c]) {
                    g2.setColor(new Color(150, 100, 30));
                    g2.fillRect(tx + 5, ty + 5, TILE - 10, TILE - 10);
                } else if (t == 'E') {
                    g2.setColor(new Color(40, 150, 40));
                    g2.fillRect(tx, ty, TILE, TILE);
                }

                if (!isCurrentlyVisible(r, c)) {
                    g2.setColor(new Color(0, 0, 0, 150));
                    g2.fillRect(tx, ty, TILE, TILE);
                }
            }
        }
        int pSize = TILE - PLAYER_PAD;
        if (walkFrames != null) {
            Image img = null;

            if (showDoorOpenImage && doorOpenImg != null) {
                img = doorOpenImg;
            }
            if (img == null) {
                if (!isMoving) {
                    img = walkFrames[0];
                } else {
                    int[] sequence = {1, 2, 3, 4};
                    img = walkFrames[sequence[animStep]];
                }
            }
            if (img != null) {
                Graphics2D gP = (Graphics2D) g2.create();
                if (!facingRight) {
                    gP.translate((int)px + pSize, (int)py);
                    gP.scale(-1, 1);
                    gP.drawImage(img, 0, 0, pSize, pSize, this);
                } else {
                    gP.drawImage(img, (int)px, (int)py, pSize, pSize, this);
                }
                gP.dispose();
            }
        }
    }

    private Point findChar(char target) {
        for (int r = 0; r < rows; r++) {
            int idx = currentMap[r].indexOf(target);
            if (idx >= 0) return new Point(idx, r);
        }
        return null;
    }

    private void revealAroundPlayer() {
        int pr = (int)(py + (TILE - PLAYER_PAD) / 2.0) / TILE;
        int pc = (int)(px + (TILE - PLAYER_PAD) / 2.0) / TILE;
        for (int r = pr - VISIBLE_RADIUS; r <= pr + VISIBLE_RADIUS; r++) {
            for (int c = pc - VISIBLE_RADIUS; c <= pc + VISIBLE_RADIUS; c++) {
                if (r >= 0 && r < rows && c >= 0 && c < cols) {
                    double dist = Math.sqrt(Math.pow(r-pr, 2) + Math.pow(c-pc, 2));
                    if (dist <= VISIBLE_RADIUS) discovered[r][c] = true;
                }
            }
        }
    }

    private boolean isCurrentlyVisible(int r, int c) {
        int pr = (int)(py + (TILE - PLAYER_PAD) / 2.0) / TILE;
        int pc = (int)(px + (TILE - PLAYER_PAD) / 2.0) / TILE;
        return Math.sqrt(Math.pow(r-pr, 2) + Math.pow(c-pc, 2)) <= VISIBLE_RADIUS;
    }

    private void tryOpenPuzzleWhenPushingDoor() {
        if (puzzleOpened) return;
        int pr = (int)(py + (TILE - PLAYER_PAD) / 2.0) / TILE;
        int pc = (int)(px + (TILE - PLAYER_PAD) / 2.0) / TILE;
        int tr = pr, tc = pc;
        if (up) tr--; else if (down) tr++; else if (left) tc--; else if (right) tc++; else return;

        if (tr < 0 || tr >= rows || tc < 0 || tc >= cols) return;
        try {
            char target = currentMap[tr].charAt(tc);
            if ("DQM".indexOf(target) != -1 && !doorOpened[tr][tc]) {
                pendingDoorR = tr; pendingDoorC = tc;
                puzzleOpened = true; paused = true; clearMovement();
                if (target == 'D') new Wordle(this).pokazOknoWpisywania();
                else if (target == 'Q') new Pytania(this).pokazOknoPytan();
                else if (target == 'M') new matma(this).pokazOknoPytan();
            }
        } catch(Exception e) {}
    }

    public String getFormattedTime() {
        long s = (elapsedTime / 1000) % 60;
        long m = (elapsedTime / (1000 * 60));
        return String.format("%02d:%02d", m, s);
    }

    public void onWordleSolved() {
        if (pendingDoorR != -1){
            doorOpened[pendingDoorR][pendingDoorC] = true;
            playSound("przejscie.wav");
            showDoorOpenImage = true;
            repaint();
            Timer restoreLookTimer = new Timer(1000, e -> {
                showDoorOpenImage = false;
                repaint();
            });
            restoreLookTimer.setRepeats(false);
            restoreLookTimer.start();
        }
        onPuzzleClosed();
    }
    public void onPuzzleClosed() {
        puzzleOpened = false;
        paused = false;
        clearMovement();
        requestFocusInWindow();
    }
    private void clearMovement() {
        up = down = left = right = false;
    }
    public static synchronized void playSound(String filepath) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    File file = new File(filepath);
                    AudioInputStream inputStream = AudioSystem.getAudioInputStream(file);
                    Clip clip = AudioSystem.getClip();
                    clip.open(inputStream);
                    clip.start();
                } catch (Exception e) {
                    System.err.println(e.getMessage());
                }
            }
        }).start();
    }
    @Override public void focusGained(FocusEvent e) {}
    @Override public void focusLost(FocusEvent e) { clearMovement(); }
    @Override public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) up = true;
        if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) down = true;
        if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) left = true;
        if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) right = true;
    }
    @Override public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) up = false;
        if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) down = false;
        if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) left = false;
        if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) right = false;
    }
    @Override public void keyTyped(KeyEvent e) {}
}
