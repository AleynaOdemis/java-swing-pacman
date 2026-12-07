import javax.swing.*;
import java.util.Random;

public class PowerUpItem implements Renderable {
    public enum PowerType {
        RANDOM,
        ENEMY_EATABLE,
        SPEED_BOOST,
        HEALTH_PLUS,
        ENEMY_SLOW,
        ENEMY_FREEZE,
        SCORE_MULTIPLIER
    }

    public final int gridX, gridY;
    public final JLabel view;
    public final PowerType type;

    public PowerUpItem(int x, int y, PowerType t) {
        this.gridX = x;
        this.gridY = y;

        if (t == PowerType.RANDOM) {
            int enumCount = PowerType.values().length;
            int randomIndex = new Random().nextInt(enumCount - 1) + 1;
            this.type = PowerType.values()[randomIndex];
        } else {
            this.type = t;
        }

        this.view = new JLabel();
        view.setBounds(x * GameConstants.TILE_SIZE, y * GameConstants.TILE_SIZE,
                GameConstants.TILE_SIZE, GameConstants.TILE_SIZE);

        switch (this.type) {
            case ENEMY_EATABLE:
                view.setIcon(new ImageIcon("assets/images/power-up/makeeatable_upgrade.png"));
                break;
            case SPEED_BOOST:
                view.setIcon(new ImageIcon("assets/images/power-up/speed_upgrade.png"));
                break;
            case HEALTH_PLUS:
                view.setIcon(new ImageIcon("assets/images/power-up/health_upgrade.png"));
                break;
            case ENEMY_SLOW:
                view.setIcon(new ImageIcon("assets/images/power-up/slowdown_upgrade.png"));
                break;
            case ENEMY_FREEZE:
                view.setIcon(new ImageIcon("assets/images/power-up/freeze_upgrade.png"));
                break;
            case SCORE_MULTIPLIER:
                view.setIcon(new ImageIcon("assets/images/power-up/score_upgrade.png"));
                break;
            default:
                break;
        }
    }
    @Override
    public JComponent getComponent() {
        return view;
    }
}
