import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;

public class GameController {
    private Thread gameThread;
    //statics
    public static GameController instance;
    public static long gameStartTime = 0;
    public static final int ENEMY_SPEED = 2;

    //graphical things and game elements
    private JFrame mainFrame;
    public JPanel gamePanel;
    private JScrollPane scrollPane;
    private JPanel overlayPanel;

    private JLabel pacmanLabel;
    private PacmanAnimator animator;
    private AudioHandler audioHandler = new AudioHandler();

    private ArrayList<TileBlock> activeBlocks = new ArrayList<>();
    private ArrayList<DotItem> activeDots = new ArrayList<>();
    public ArrayList<PowerUpItem> activePowerUps = new ArrayList<>();
    private ArrayList<GhostEntity> activeGhosts = new ArrayList<>();

    //pacman situation
    private int pacmanX, pacmanY;
    private int directionCurrent = 1;
    private int directionWanted = 1;

    private int score = 0;
    private int lives = 3;
    private int ghostMultiplier = 1;

    //PowerUp
    public boolean speedBoostActive = false;
    public long speedBoostStart = 0;
    public boolean enemySlowdownActive = false;
    public boolean enemyFreezeActive = false;
    public long enemyEffectStart = 0;
    public boolean scoreMultiplierActive = false;
    public int scoreMultiplier = 1;
    public long scoreMultiplierStart = 0;

    //top panel components
    private JLabel livesLabel;
    private JLabel timeLabel;
    private JLabel scoreLabel;
    private JButton mainMenuButton;

    //map
    private String currentMapPath = "smallMap.txt";
    private int mapWidthTiles = 0;
    private int mapHeightTiles = 0;

    //first pacman location
    private int initialPacmanX, initialPacmanY;

    //ghosts locations
    public final List<GhostInfo> savedGhostInfos = new ArrayList<>();

    public static class GhostInfo {
        public final int gridX, gridY, type;
        public GhostInfo(int x, int y, int t) {
            this.gridX = x;
            this.gridY = y;
            this.type = t;
        }
    }


    private boolean gameRunning = false;
    private boolean exitThread = false;
    private long actualStartTime = 0;


    public JLabel getPacmanLabel() {
        return pacmanLabel;
    }
    public int getDirectionCurrent() {
        return directionCurrent;
    }

    //main menu
    public void showMainMenu() {
        JFrame frame = createBaseFrame();
        frame.setLayout(new GridLayout(5, 3, 20, 20));

        JButton playBtn = new JButton("New Game");
        playBtn.addActionListener(e -> {
            frame.dispose();
            chooseMapMenu();
        });

        JButton highScoreBtn = new JButton("High Scores");
        highScoreBtn.addActionListener(e -> {
            frame.dispose();
            showHighScores();
        });

        JButton exitBtn = new JButton("Exit");
        exitBtn.addActionListener(e -> System.exit(0));

        frame.add(Box.createGlue()); frame.add(Box.createGlue()); frame.add(Box.createGlue());
        frame.add(Box.createGlue()); frame.add(playBtn); frame.add(Box.createGlue());
        frame.add(Box.createGlue()); frame.add(highScoreBtn); frame.add(Box.createGlue());
        frame.add(Box.createGlue()); frame.add(exitBtn); frame.add(Box.createGlue());

        frame.setVisible(true);
    }

    // map chooser menu
    private void chooseMapMenu() {
        JFrame frame = createBaseFrame();
        frame.setLayout(new GridLayout(3, 1, 20, 20));

        JButton smallBtn = new JButton("Small (20×15)");
        smallBtn.addActionListener(e -> {
            frame.dispose();
            startNewGame("smallMap.txt");
        });

        JButton mediumBtn = new JButton("Medium (30×20)");
        mediumBtn.addActionListener(e -> {
            frame.dispose();
            startNewGame("mediumMap.txt");
        });

        JButton largeBtn = new JButton("Large (40×25)");
        largeBtn.addActionListener(e -> {
            frame.dispose();
            startNewGame("largeMap.txt");
        });

        frame.add(Box.createVerticalGlue());
        frame.add(smallBtn);
        frame.add(mediumBtn);
        frame.add(largeBtn);
        frame.add(Box.createVerticalGlue());

        frame.setVisible(true);
    }

    //high score screen
    private void showHighScores() {
        JFrame frame = createBaseFrame();
        frame.setLayout(new BorderLayout());

        JButton backBtn = new JButton("Return");
        backBtn.addActionListener(e -> {
            frame.dispose();
            showMainMenu();
        });
        frame.add(backBtn, BorderLayout.PAGE_START);

        ArrayList<HighScoreEntry> scores;
        try {
            scores = HighScoreEntry.loadAll();
        } catch (IOException | ClassNotFoundException ex) {
            throw new RuntimeException(ex);
        }
        scores.sort(Collections.reverseOrder(Comparator.comparingInt(h -> h.scoreValue)));

        JList<HighScoreEntry> list = new JList<>(new Vector<>(scores));
        list.setForeground(Color.WHITE);
        list.setBackground(Color.BLACK);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(800, 600));
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        frame.add(scroll, BorderLayout.CENTER);

        frame.pack();
        frame.setVisible(true);
    }

    // new game from menu
    private void startNewGame(String mapFileName) {
        // Mevcut pencere ve thread'leri durdur
        if (mainFrame != null) {
            stopAllThreads();
            mainFrame.dispose();
        }

        resetGameState();

        this.currentMapPath = mapFileName;

        exitThread = false;

        setupGameWindow();

        loadMapAndEntities();

        mainFrame.pack();
        mainFrame.setResizable(true);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);

        audioHandler.playBackground();
    }

    //restart the game
    private void restartCurrentGame() {
        stopAllThreads();
        exitThread = false;

        pacmanX = initialPacmanX;
        pacmanY = initialPacmanY;
        pacmanLabel.setLocation(pacmanX, pacmanY);
        pacmanLabel.repaint();

        for (GhostEntity g : activeGhosts) {
            gamePanel.remove(g.getLabel());
        }
        activeGhosts.clear();

        for (GhostInfo info : savedGhostInfos) {
            GhostEntity ge = new GhostEntity(info.gridX, info.gridY, info.type);
            activeGhosts.add(ge);
            gamePanel.add(ge.getLabel());
            ge.start();
        }

        if (animator != null) {
            animator.running = false;
        }
        animator = new PacmanAnimator(this);
        animator.start();

        actualStartTime = System.currentTimeMillis();
        gameStartTime = actualStartTime;
        gameRunning = true;

        audioHandler.playBackground();

        scrollPane.getViewport().setViewPosition(new Point(0, 0));

        gamePanel.revalidate();
        gamePanel.repaint();

        new Thread(this::gameLoop).start();

        SwingUtilities.invokeLater(() -> mainFrame.requestFocusInWindow());
    }



    //game state
    private void resetGameState() {
        score = 0;
        lives = 3;
        ghostMultiplier = 1;
        speedBoostActive = false;
        enemySlowdownActive = false;
        enemyFreezeActive = false;
        scoreMultiplierActive = false;
        directionCurrent = directionWanted = 1;
        gameRunning = false;

        activeBlocks.clear();
        activeDots.clear();
        activePowerUps.clear();
        activeGhosts.clear();
        savedGhostInfos.clear();
    }

    private JFrame createBaseFrame() {
        JFrame frame = new JFrame();
        frame.setTitle("Pacman");
        frame.setSize(800, 600);
        frame.setBounds(500, 300, 800, 600);
        frame.getContentPane().setBackground(Color.BLACK);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(null);
        return frame;
    }

    private void setupGameWindow() {
        JFrame f = new JFrame();
        f.setTitle("Pacman");
        f.setBounds(500, 200, 800, 600);
        f.getContentPane().setBackground(Color.BLACK);
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout());
        mainFrame = f;

        gamePanel = new JPanel(null);
        gamePanel.setBackground(Color.BLACK);

        scrollPane = new JScrollPane(gamePanel);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainFrame.add(scrollPane, BorderLayout.CENTER);

        overlayPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        overlayPanel.setOpaque(true);
        overlayPanel.setBackground(Color.BLACK);
        overlayPanel.setPreferredSize(new Dimension(0, 30));
        f.add(overlayPanel, BorderLayout.NORTH);

        livesLabel = new JLabel("Lives: " + lives);
        livesLabel.setForeground(Color.WHITE);
        livesLabel.setFont(livesLabel.getFont().deriveFont(Font.PLAIN, 14f));
        overlayPanel.add(livesLabel);

        timeLabel = new JLabel("Time: 0s");
        timeLabel.setForeground(Color.WHITE);
        timeLabel.setFont(timeLabel.getFont().deriveFont(Font.PLAIN, 14f));
        overlayPanel.add(timeLabel);

        scoreLabel = new JLabel("Score: " + score);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(scoreLabel.getFont().deriveFont(Font.PLAIN, 14f));
        overlayPanel.add(scoreLabel);

        mainMenuButton = new JButton("Main Menu");
        mainMenuButton.setFocusable(false);
        mainMenuButton.addActionListener(e -> {
            audioHandler.stopBackground();
            exitThread = true;
            stopAllThreads();
            mainFrame.dispose();
            showMainMenu();
        });
        overlayPanel.add(mainMenuButton);

        pacmanLabel = new JLabel(new ImageIcon("assets/images/pacman-right/1.png"));
        pacmanLabel.setSize(GameConstants.TILE_SIZE, GameConstants.TILE_SIZE);
        gamePanel.add(pacmanLabel);

        f.setFocusable(true);
        f.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!gameRunning) return;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_E:
                        openSaveDialog();
                        break;
                    case KeyEvent.VK_LEFT:
                        directionWanted = 0;
                        break;
                    case KeyEvent.VK_RIGHT:
                        directionWanted = 1;
                        break;
                    case KeyEvent.VK_UP:
                        directionWanted = 2;
                        break;
                    case KeyEvent.VK_DOWN:
                        directionWanted = 3;
                        break;
                }
            }
        });

        animator = new PacmanAnimator(this);
        animator.start();

        gameRunning = true;

        SwingUtilities.invokeLater(() -> f.requestFocusInWindow());
    }

    private void loadMapAndEntities() {
        gamePanel.removeAll();
        activeBlocks.clear();
        activeDots.clear();
        activePowerUps.clear();
        activeGhosts.clear();
        savedGhostInfos.clear();

        gamePanel.add(pacmanLabel);

        MapLoader loader = new MapLoader("assets/" + currentMapPath, pacmanLabel);
        loader.loadInto(
                gamePanel,
                activeBlocks,
                activeDots,
                activePowerUps,
                activeGhosts
        );
        mapWidthTiles = loader.getMapWidth();
        mapHeightTiles = loader.getMapHeight();

        pacmanLabel.setLocation(pacmanX, pacmanY);
        pacmanLabel.repaint();

        initialPacmanX = pacmanX;
        initialPacmanY = pacmanY;

        int mazePixelWidth  = (mapWidthTiles + 1) * GameConstants.TILE_SIZE;
        int mazePixelHeight = (mapHeightTiles + 1) * GameConstants.TILE_SIZE;
        gamePanel.setPreferredSize(new Dimension(mazePixelWidth, mazePixelHeight));

        scrollPane.getViewport().setViewPosition(new Point(0, 0));

        actualStartTime = System.currentTimeMillis() + 1000;
        gameStartTime = actualStartTime;

        for (GhostEntity g : activeGhosts) {
            g.start();
        }

        new Thread(this::gameLoop).start();
    }

    private void gameLoop() {
        boolean firstTick = true;
        while (gameRunning) {
            Utils.sleepNoException(20);
            if (exitThread) return;

            if (firstTick && System.currentTimeMillis() < gameStartTime) {
                continue;
            }
            if (firstTick) {
                actualStartTime = System.currentTimeMillis();
                firstTick = false;
            }

            livesLabel.setText("Lives: " + lives);
            long elapsedMillis = System.currentTimeMillis() - actualStartTime;
            long elapsedSeconds = elapsedMillis / 1000;
            timeLabel.setText("Time: " + elapsedSeconds + "s");
            scoreLabel.setText("Score: " + score);

            long now = System.currentTimeMillis();
            if (enemySlowdownActive && now > enemyEffectStart + 5000) {
                enemySlowdownActive = false;
                enemyFreezeActive = false;
            }
            if (speedBoostActive && now > speedBoostStart + 5000) {
                speedBoostActive = false;
            }
            if (scoreMultiplierActive && now > scoreMultiplierStart + 10000) {
                scoreMultiplierActive = false;
                scoreMultiplier = 1;
            }

            int moveSpeed = ENEMY_SPEED;
            if (speedBoostActive) {
                moveSpeed = (int) (ENEMY_SPEED * 1.5);
            }

            int[] pacTile = getPacmanTile();
            Point centerPoint = new Point(pacmanX + GameConstants.TILE_SIZE / 2,
                    pacmanY + GameConstants.TILE_SIZE / 2);
            double distToTile = new Point(pacTile[0] * GameConstants.TILE_SIZE,
                    pacTile[1] * GameConstants.TILE_SIZE)
                    .distance(centerPoint);
            if (distToTile < moveSpeed) {
                pacmanX = pacTile[0] * GameConstants.TILE_SIZE;
                pacmanY = pacTile[1] * GameConstants.TILE_SIZE;
            }

            if (directionWanted == 0 && canMoveLeft(1)) directionCurrent = 0;
            if (directionWanted == 1 && canMoveRight(1)) directionCurrent = 1;
            if (directionWanted == 2 && canMoveUp(1)) directionCurrent = 2;
            if (directionWanted == 3 && canMoveDown(1)) directionCurrent = 3;

            if (directionCurrent == 0) {
                if (canMoveLeft(moveSpeed)) pacmanX -= moveSpeed;
                else if (canMoveLeft(1)) pacmanX -= 1;
            }
            if (directionCurrent == 1) {
                if (canMoveRight(moveSpeed)) pacmanX += moveSpeed;
                else if (canMoveRight(1)) pacmanX += 1;
            }
            if (directionCurrent == 2) {
                if (canMoveUp(moveSpeed)) pacmanY -= moveSpeed;
                else if (canMoveUp(1)) pacmanY -= 1;
            }
            if (directionCurrent == 3) {
                if (canMoveDown(moveSpeed)) pacmanY += moveSpeed;
                else if (canMoveDown(1)) pacmanY += 1;
            }

            int mazePixelWidth = (mapWidthTiles + 1) * GameConstants.TILE_SIZE;
            if (pacmanX < 0) {
                pacmanX = mazePixelWidth - GameConstants.TILE_SIZE;
            } else if (pacmanX > mazePixelWidth - GameConstants.TILE_SIZE) {
                pacmanX = 0;
            }

            for (GhostEntity ge : activeGhosts) {
                if (intersects(ge.getLabel(), pacmanLabel)) {
                    GhostEntity.GhostState gs = ge.getGhostState();
                    if (gs == GhostEntity.GhostState.EATABLE) {
                        ge.eatenByPacman();
                        score += 200 * ghostMultiplier * scoreMultiplier;
                        ghostMultiplier++;
                    } else if (gs == GhostEntity.GhostState.NORMAL) {
                        if (lives > 1) {
                            lives--;
                            SwingUtilities.invokeLater(this::restartCurrentGame);
                            return;
                        } else {
                            SwingUtilities.invokeLater(() -> {
                                audioHandler.stopBackground();
                                JOptionPane.showMessageDialog(
                                        null,
                                        "You lost",
                                        "Game Over",
                                        JOptionPane.INFORMATION_MESSAGE
                                );
                                exitThread = true;
                                stopAllThreads();
                                mainFrame.dispose();
                                openSaveDialog();
                            });
                            return;
                        }
                    }
                }
            }

            for (int i = 0; i < activeDots.size(); i++) {
                DotItem d = activeDots.get(i);
                if (d.gridX == pacTile[0] && d.gridY == pacTile[1]) {
                    audioHandler.playEffect("assets/music/chomp.wav");
                    SwingUtilities.invokeLater(() -> {
                        gamePanel.remove(d.view);
                        gamePanel.revalidate();
                        gamePanel.repaint();
                        mainFrame.revalidate();
                        mainFrame.repaint();
                    });
                    activeDots.remove(i);
                    score += 10 * scoreMultiplier;
                    break;
                }
            }

            if (activeDots.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    audioHandler.stopBackground();
                    openSaveDialog();
                    exitThread = true;
                    stopAllThreads();
                    JOptionPane.showMessageDialog(mainFrame, "You won!");
                });
                return;
            }

            for (int i = 0; i < activePowerUps.size(); i++) {
                PowerUpItem pu = activePowerUps.get(i);
                if (pu.gridX == pacTile[0] && pu.gridY == pacTile[1]) {
                    applyPowerUp(pu.type);
                    SwingUtilities.invokeLater(() -> {
                        gamePanel.remove(pu.view);
                        gamePanel.repaint();
                    });
                    activePowerUps.remove(i);
                    break;
                }
            }

            SwingUtilities.invokeLater(() -> {
                pacmanLabel.setLocation(pacmanX, pacmanY);
                pacmanLabel.repaint();
            });
        }
    }

    private int[] getPacmanTile() {
        int cx = pacmanX + GameConstants.TILE_SIZE / 2;
        int cy = pacmanY + GameConstants.TILE_SIZE / 2;
        return new int[]{ cx / GameConstants.TILE_SIZE, cy / GameConstants.TILE_SIZE };
    }

    private boolean canMoveLeft(int speed) {
        return !isBlocked(pacmanX - speed, pacmanY + 1)
                && !isBlocked(pacmanX - speed, pacmanY + GameConstants.TILE_SIZE - 1);
    }
    private boolean canMoveRight(int speed) {
        return !isBlocked(pacmanX + GameConstants.TILE_SIZE + speed, pacmanY + 1)
                && !isBlocked(pacmanX + GameConstants.TILE_SIZE + speed, pacmanY + GameConstants.TILE_SIZE - 1);
    }
    private boolean canMoveUp(int speed) {
        return !isBlocked(pacmanX + 1, pacmanY - speed)
                && !isBlocked(pacmanX + GameConstants.TILE_SIZE - 1, pacmanY - speed);
    }
    private boolean canMoveDown(int speed) {
        return !isBlocked(pacmanX + 1, pacmanY + GameConstants.TILE_SIZE + speed)
                && !isBlocked(pacmanX + GameConstants.TILE_SIZE - 1, pacmanY + GameConstants.TILE_SIZE + speed);
    }

    public boolean isBlocked(int pixelX, int pixelY) {
        int tx = pixelX / GameConstants.TILE_SIZE;
        int ty = pixelY / GameConstants.TILE_SIZE;
        if (tx < 0 || tx > mapWidthTiles || ty < 0 || ty > mapHeightTiles) return true;
        for (TileBlock b : activeBlocks) {
            if (b.gridX == tx && b.gridY == ty) return true;
        }
        return false;
    }

    private void applyPowerUp(PowerUpItem.PowerType type) {
        switch (type) {
            case ENEMY_EATABLE:
                for (GhostEntity ge : activeGhosts) {
                    ge.makeVulnerable();
                }
                ghostMultiplier = 1;
                break;
            case SPEED_BOOST:
                speedBoostActive = true;
                speedBoostStart = System.currentTimeMillis();
                break;
            case HEALTH_PLUS:
                lives++;
                break;
            case ENEMY_SLOW:
                enemySlowdownActive = true;
                enemyFreezeActive = false;
                enemyEffectStart = System.currentTimeMillis();
                break;
            case ENEMY_FREEZE:
                enemySlowdownActive = true;
                enemyFreezeActive = true;
                enemyEffectStart = System.currentTimeMillis();
                break;
            case SCORE_MULTIPLIER:
                scoreMultiplierActive = true;
                scoreMultiplier = 2;
                scoreMultiplierStart = System.currentTimeMillis();
                break;
            default:
                break;
        }
    }

    private void stopAllThreads() {
        for (GhostEntity g : activeGhosts) {
            g.terminate();
        }
        if (animator != null) animator.running = false;
        exitThread = true;
        gameRunning = false;
    }

    private boolean intersects(JLabel a, JLabel b) {
        return a.getBounds().intersects(b.getBounds());
    }

    private void openSaveDialog() {
        JFrame f = new JFrame("Save Score");
        f.getContentPane().setBackground(Color.BLACK);
        f.setLayout(new FlowLayout());

        JLabel lbl = new JLabel("Name:");
        lbl.setForeground(Color.WHITE);
        f.add(lbl);

        JTextField tf = new JTextField(16);
        f.add(tf);

        JButton confirm = new JButton("Save");
        confirm.addActionListener(e2 -> {
            if (tf.getText().isEmpty()) {
                JOptionPane.showMessageDialog(f, "Lütfen bir isim girin");
                return;
            }
            HighScoreEntry entry = new HighScoreEntry(tf.getText(), score);
            try {
                HighScoreEntry.save(entry);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            f.dispose();
            showMainMenu();
        });
        f.add(confirm);

        f.pack();
        f.setVisible(true);
    }

    public void setInitialPacmanPosition(int x, int y) {
        this.pacmanX = x;
        this.pacmanY = y;
    }
}
