import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class GhostEntity extends Thread {
    public enum GhostState { NORMAL, EATABLE, RETURNING }

    private static final int DIR_LEFT  = 0;
    private static final int DIR_RIGHT = 1;
    private static final int DIR_UP    = 2;
    private static final int DIR_DOWN  = 3;

    private final Point startTile;       // Başlangıç grid hücresi
    private Point targetTile = null;     // Hedef grid hücresi
    private int posX, posY;              // Piksel düzeyindeki konum
    private int lastDirection = DIR_DOWN;
    private final ImageIcon normalIcon;
    private final ImageIcon vulnerableIcon;
    private final ImageIcon returnIcon;
    private GhostState currentState = GhostState.NORMAL;

    private boolean vulnerableTimerActive = false;
    private long vulnerableEndTime = 0;
    private boolean runningThread = true;

    private final JLabel label = new JLabel();

    public GhostEntity(int gridX, int gridY, int type) {
        this.startTile = new Point(gridX, gridY);
        this.posX = gridX * GameConstants.TILE_SIZE;
        this.posY = gridY * GameConstants.TILE_SIZE;

        String[] typeNames = {"blinky", "inky", "pinky", "clyde"};
        this.normalIcon = new ImageIcon("assets/images/ghosts/" + typeNames[type] + ".png");
        this.vulnerableIcon = new ImageIcon("assets/images/ghosts/blue_ghost.png");
        this.returnIcon = this.vulnerableIcon;

        label.setBounds(posX, posY, GameConstants.TILE_SIZE, GameConstants.TILE_SIZE);
        label.setIcon(normalIcon);
    }

    public JLabel getLabel() {
        return label;
    }

    public GhostState getGhostState() {
        return currentState;
    }

    public void makeVulnerable() {
        if (currentState != GhostState.NORMAL && currentState != GhostState.EATABLE) return;
        currentState = GhostState.EATABLE;
        SwingUtilities.invokeLater(() -> label.setIcon(vulnerableIcon));
        vulnerableTimerActive = true;
        vulnerableEndTime = System.currentTimeMillis() + 10000;
    }

    public void eatenByPacman() {
        if (currentState == GhostState.RETURNING) return;
        vulnerableTimerActive = false;
        vulnerableEndTime = 0;
        currentState = GhostState.RETURNING;

        SwingUtilities.invokeLater(() -> {
            label.setIcon(returnIcon);
            label.setVisible(false);
        });

        // Başlangıç noktasına dön
        posX = startTile.x * GameConstants.TILE_SIZE;
        posY = startTile.y * GameConstants.TILE_SIZE;

        currentState = GhostState.NORMAL;
        SwingUtilities.invokeLater(() -> {
            label.setIcon(normalIcon);
            label.setLocation(posX, posY);
            label.setVisible(true);
            label.repaint();
        });
    }

    @Override
    public void run() {
        long lastSpawn = System.currentTimeMillis();
        Random rng = new Random();

        while (runningThread) {
            Utils.sleepNoException(50);

            // Oyun henüz başlamadıysa bekle
            if (System.currentTimeMillis() < GameController.gameStartTime) {
                continue;
            }

            // Her 5 saniyede bir rastgele PowerUp spawnla (%25 ihtimal)
            if (System.currentTimeMillis() > lastSpawn + 5000) {
                lastSpawn = System.currentTimeMillis();
                if (currentState != GhostState.RETURNING && rng.nextInt(100) < 25) {
                    Point currTile = getCurrentTile();
                    PowerUpItem pu = new PowerUpItem(currTile.x, currTile.y, PowerUpItem.PowerType.RANDOM);
                    SwingUtilities.invokeLater(() -> {
                        GameController.instance.activePowerUps.add(pu);
                        GameController.instance.gamePanel.add(pu.view);
                    });
                }
            }

            // Vulnerable süresi bitti mi?
            if (vulnerableTimerActive && System.currentTimeMillis() > vulnerableEndTime) {
                currentState = GhostState.NORMAL;
                SwingUtilities.invokeLater(() -> label.setIcon(normalIcon));
                vulnerableTimerActive = false;
                vulnerableEndTime = 0;
            }

            // Eğer bir hedef hücre atanmamışsa, yeni bir yön seç
            if (targetTile == null) {
                Point currTile = getCurrentTile();
                ArrayList<Integer> dirs = computeAvailableDirections(currTile);
                if (!dirs.isEmpty()) {
                    lastDirection = dirs.get(rng.nextInt(dirs.size()));
                    int nx = currTile.x, ny = currTile.y;
                    switch (lastDirection) {
                        case DIR_RIGHT -> nx++;
                        case DIR_LEFT  -> nx--;
                        case DIR_UP    -> ny--;
                        case DIR_DOWN  -> ny++;
                    }
                    targetTile = new Point(nx, ny);
                }
            }

            // Hedef hücreye doğru adım adım hareket et (piksel düzeyinde, birer piksel olarak)
            if (targetTile != null) {
                int targetPixelX = targetTile.x * GameConstants.TILE_SIZE;
                int targetPixelY = targetTile.y * GameConstants.TILE_SIZE;

                int speed = GameController.ENEMY_SPEED;
                if (GameController.instance.enemySlowdownActive) {
                    speed = (GameController.instance.enemyFreezeActive ? 0 : 1);
                }

                // X yönlü hareket
                if (posX != targetPixelX) {
                    int dx = (targetPixelX > posX) ? 1 : -1;
                    for (int i = 0; i < speed; i++) {
                        // Bir piksel hareket etmeden önce kontrol et
                        int nextX = posX + dx;
                        // İki dikey köşe noktası için kontrol:
                        int checkX = (dx == 1) ? nextX + GameConstants.TILE_SIZE - 1 : nextX;
                        int topY    = posY + 1;
                        int botY    = posY + GameConstants.TILE_SIZE - 1;
                        if (GameController.instance.isBlocked(checkX, topY) ||
                                GameController.instance.isBlocked(checkX, botY)) {
                            // Engel varsa hedefe ulaşamaz, hedefi sıfırla
                            targetTile = null;
                            break;
                        } else {
                            posX = nextX;
                        }
                    }
                }
                // Y yönlü hareket
                else if (posY != targetPixelY) {
                    int dy = (targetPixelY > posY) ? 1 : -1;
                    for (int i = 0; i < speed; i++) {
                        int nextY = posY + dy;
                        int checkY = (dy == 1) ? nextY + GameConstants.TILE_SIZE - 1 : nextY;
                        int leftX  = posX + 1;
                        int rightX = posX + GameConstants.TILE_SIZE - 1;
                        if (GameController.instance.isBlocked(leftX, checkY) ||
                                GameController.instance.isBlocked(rightX, checkY)) {
                            targetTile = null;
                            break;
                        } else {
                            posY = nextY;
                        }
                    }
                }

                // Hedefe ulaştı mı?
                if (posX == targetPixelX && posY == targetPixelY) {
                    targetTile = null;
                }
            }

            // JLabel konumunu EDT üzerinden güncelle
            if (label.isValid()) {
                SwingUtilities.invokeLater(() -> {
                    label.setLocation(posX, posY);
                    label.repaint();
                });
            }
        }
    }

    /**
     * Şu anda hangi grid hücresinde olduğunu döner.
     * (posX,posY) piksel değerlerinin ortalanıp hücre numarasına
     * bölünerek hesaplanması.
     */
    private Point getCurrentTile() {
        int centerX = posX + GameConstants.TILE_SIZE / 2;
        int centerY = posY + GameConstants.TILE_SIZE / 2;
        return new Point(centerX / GameConstants.TILE_SIZE,
                centerY / GameConstants.TILE_SIZE);
    }

    /**
     * Kendisinin bulunduğu grid hücresi 'tile' verildiğinde,
     * dört yönden hangilerinin blok içermediğini (duvar yoksa)
     * kontrol edip, geçilebilen yönlerin listesini döner.
     */
    private ArrayList<Integer> computeAvailableDirections(Point tile) {
        ArrayList<Integer> dirs = new ArrayList<>();
        dirs.add(DIR_LEFT);
        dirs.add(DIR_RIGHT);
        dirs.add(DIR_UP);
        dirs.add(DIR_DOWN);

        dirs.removeIf(dir -> {
            int checkX = tile.x, checkY = tile.y;
            switch (dir) {
                case DIR_RIGHT -> checkX = tile.x + 1;
                case DIR_LEFT  -> checkX = tile.x - 1;
                case DIR_UP    -> checkY = tile.y - 1;
                case DIR_DOWN  -> checkY = tile.y + 1;
            }
            // Komşu hücrenin tam orta pikselini bul
            int pixelX = checkX * GameConstants.TILE_SIZE + GameConstants.TILE_SIZE / 2;
            int pixelY = checkY * GameConstants.TILE_SIZE + GameConstants.TILE_SIZE / 2;
            return GameController.instance.isBlocked(pixelX, pixelY);
        });

        // Eğer birden fazla seçenek varsa ve geriye dönme opsiyonu varsa, o yönü çıkar
        if (dirs.size() > 1) {
            int opp = invertDir(lastDirection);
            dirs.removeIf(d -> d == opp);
        }
        return dirs;
    }

    /** Verilen yönün tersi (left↔right, up↔down) */
    private int invertDir(int d) {
        return switch (d) {
            case DIR_LEFT  -> DIR_RIGHT;
            case DIR_RIGHT -> DIR_LEFT;
            case DIR_UP    -> DIR_DOWN;
            case DIR_DOWN  -> DIR_UP;
            default        -> -1;
        };
    }

    public void terminate() {
        runningThread = false;
    }
}
