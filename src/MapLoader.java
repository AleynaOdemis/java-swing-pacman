import java.awt.Point;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.*;


public class MapLoader {
    private final String mapFilePath;
    private final JLabel pacmanLabel;
    private int mapWidth = 0;
    private int mapHeight = 0;

    public MapLoader(String mapFilePath, JLabel pacmanLabelRef) {
        this.mapFilePath = mapFilePath;
        this.pacmanLabel = pacmanLabelRef;
    }

    public void loadInto(JPanel gamePanel,
                         ArrayList<TileBlock> outBlocks,
                         ArrayList<DotItem> outDots,
                         ArrayList<PowerUpItem> outPowerUps,
                         ArrayList<GhostEntity> outGhosts) {
        File mapFile = new File(mapFilePath);
        Scanner scanner;
        try {
            scanner = new Scanner(mapFile);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("Harita dosyası bulunamadı: " + mapFilePath, e);
        }

        int y = 0;
        while (scanner.hasNextLine()) {
            char[] lineChars = scanner.nextLine().toCharArray();
            for (int x = 0; x < lineChars.length; x++) {
                char c = lineChars[x];
                if (c == '#') {
                    TileBlock tb = new TileBlock(x, y);
                    outBlocks.add(tb);
                    gamePanel.add(tb.view);

                } else if (c == '.') {
                    DotItem d = new DotItem(x, y);
                    outDots.add(d);
                    gamePanel.add(d.view);

                } else if (c == 'o') {
                    PowerUpItem pu = new PowerUpItem(x, y, PowerUpItem.PowerType.RANDOM);
                    outPowerUps.add(pu);
                    gamePanel.add(pu.view);

                } else if (c == 'S') {
                    int px = x * GameConstants.TILE_SIZE;
                    int py = y * GameConstants.TILE_SIZE;
                    pacmanLabel.setLocation(px, py);
                    pacmanLabel.repaint();
                    GameController.instance.setInitialPacmanPosition(px, py);

                } else if (c >= '0' && c <= '3') {
                    int ghostType = c - '0';
                    GhostEntity ge = new GhostEntity(x, y, ghostType);
                    outGhosts.add(ge);
                    gamePanel.add(ge.getLabel());

                    GameController.instance.savedGhostInfos
                            .add(new GameController.GhostInfo(x, y, ghostType));
                }

                if (x > mapWidth) {
                    mapWidth = x;
                }
            }
            if (y > mapHeight) {
                mapHeight = y;
            }
            y++;
        }
        scanner.close();
    }

    public int getMapWidth() {
        return mapWidth;
    }
    public int getMapHeight() {
        return mapHeight;
    }
}
