import ui.LoginFrame;

import javax.swing.*;

public class Main {
  public static void main(String[] args) {
    // Run on the Event Dispatch Thread (good practice for Swing)
    SwingUtilities.invokeLater(() -> {
      LoginFrame login = new LoginFrame();
      login.setVisible(true);
    });
  }
}