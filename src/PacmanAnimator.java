import javax.swing.*;

public class PacmanAnimator extends Thread {
    private final ImageIcon[][] animationFrames = new ImageIcon[4][3];
    private final GameController controller;
    public boolean running = true;

    public PacmanAnimator(GameController ctrl) {
        this.controller = ctrl;
        animationFrames[0][0] = new ImageIcon("assets/images/pacman-left/1.png");
        animationFrames[0][1] = new ImageIcon("assets/images/pacman-left/2.png");
        animationFrames[0][2] = new ImageIcon("assets/images/pacman-left/3.png");

        animationFrames[1][0] = new ImageIcon("assets/images/pacman-right/1.png");
        animationFrames[1][1] = new ImageIcon("assets/images/pacman-right/2.png");
        animationFrames[1][2] = new ImageIcon("assets/images/pacman-right/3.png");

        animationFrames[2][0] = new ImageIcon("assets/images/pacman-up/1.png");
        animationFrames[2][1] = new ImageIcon("assets/images/pacman-up/2.png");
        animationFrames[2][2] = new ImageIcon("assets/images/pacman-up/3.png");

        animationFrames[3][0] = new ImageIcon("assets/images/pacman-down/1.png");
        animationFrames[3][1] = new ImageIcon("assets/images/pacman-down/2.png");
        animationFrames[3][2] = new ImageIcon("assets/images/pacman-down/3.png");
    }

    @Override
    public void run() {
        int frameCount = 0;
        while (running) {
            Utils.sleepNoException(20);

            JLabel pacLabel = controller.getPacmanLabel();
            if (pacLabel == null || !pacLabel.isValid()) {
                continue;
            }

            frameCount++;
            int idx = (frameCount / 5) % 3;
            int dir = controller.getDirectionCurrent();
            SwingUtilities.invokeLater(() -> pacLabel.setIcon(animationFrames[dir][idx]));
        }
    }
}
