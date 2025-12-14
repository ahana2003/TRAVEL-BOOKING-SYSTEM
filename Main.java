// Main.java
public class Main {
    public static void main(String[] args) {
        // Start the login frame on the EDT
        javax.swing.SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
