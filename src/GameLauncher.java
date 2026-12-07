import javax.swing.*;

public class GameLauncher {
    public static void main(String[] args) {
        GameController controller = new GameController();
        GameController.instance = controller;
        controller.showMainMenu();
    }
}
