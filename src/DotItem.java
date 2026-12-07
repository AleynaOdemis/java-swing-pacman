import javax.swing.*;

public class DotItem implements Renderable {
    public final int gridX, gridY;
    public final JLabel view;

    public DotItem(int x, int y) {
        this.gridX = x;
        this.gridY = y;
        this.view = new JLabel();
        view.setBounds(x * GameConstants.TILE_SIZE, y * GameConstants.TILE_SIZE,
                GameConstants.TILE_SIZE, GameConstants.TILE_SIZE);
        view.setIcon(new ImageIcon("assets/images/other/dot.png"));
    }
    @Override
    public JComponent getComponent() {
        return view;
    }
}
