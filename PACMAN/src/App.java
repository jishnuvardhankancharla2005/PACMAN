import javax.swing.*;
import java.awt.*;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::createAndShow);
    }

    private static void createAndShow() {

        JFrame frame = new JFrame("Pac Man");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setUndecorated(true);

        // root with CardLayout: "menu" and "game"
        CardLayout cardLayout = new CardLayout();
        JPanel root = new JPanel(cardLayout);

        // game panel (your existing class)
        PacMan pacmanGame = new PacMan();

        // ----- main menu panel with Pac-Man themed background -----
        JPanel menu = new PacmanBackgroundPanel();   // custom panel (see class below)

        // inner centered panel
        JPanel center = new JPanel();
        center.setOpaque(false);                     // let background show through
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        // title / logo
        JLabel title = new JLabel("PACMAN");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(new Color(255, 231, 55));     // Pac-Man yellow 
        title.setFont(new Font("Arial", Font.BOLD, 60));

        center.add(Box.createVerticalStrut(40));
        center.add(title);
        center.add(Box.createVerticalStrut(40));

        JButton playBtn = new JButton("Play");
        JButton quitBtn = new JButton("Quit");

        Dimension btnSize = new Dimension(200, 50);
        playBtn.setMaximumSize(btnSize);
        quitBtn.setMaximumSize(btnSize);
        playBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Pac‑Man color style for buttons (yellow text on dark, blue focus)
        Color mazeBlue = new Color(25, 25, 166);          // neon blue maze color 
        Color pacYellow = new Color(255, 231, 55);        // Pac-Man yellow 
        Color ghostRed  = new Color(255, 0, 0);           // Blinky 
        Color ghostCyan = new Color(0, 255, 255);         // Inky 

        styleButton(playBtn, pacYellow, mazeBlue, ghostCyan);
        styleButton(quitBtn, pacYellow, mazeBlue, ghostRed);

        center.add(playBtn);
        center.add(Box.createVerticalStrut(20));
        center.add(quitBtn);
        center.add(Box.createVerticalStrut(40));

        // put inner panel in center so it is centered on screen
        menu.add(center); // GridBagLayout inside PacmanBackgroundPanel centers this

        // button actions
        playBtn.addActionListener(e -> {
            cardLayout.show(root, "game");
            pacmanGame.requestFocusInWindow();
        });
        quitBtn.addActionListener(e -> System.exit(0));

        // add cards
        root.add(menu, "menu");
        root.add(pacmanGame, "game");

        frame.add(root);

        // fullscreen
        GraphicsDevice gd = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice();
        gd.setFullScreenWindow(frame);

        // show menu first
        cardLayout.show(root, "menu");
    }

    // Helper to style buttons with Pac-Man colors
    private static void styleButton(JButton btn, Color fg, Color bg, Color border) {
        btn.setFocusPainted(false);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(border, 3));
        btn.setFont(new Font("Arial", Font.BOLD, 20));
    }
}

// Panel that paints a Pac-Man style background
class PacmanBackgroundPanel extends JPanel {

    private final Color mazeBlue  = new Color(25, 25, 166);   // maze wall blue 
    private final Color mazeDark  = new Color(0, 0, 40);      // dark background
    private final Color pelletDot = new Color(255, 231, 55);  // pellet / Pac-Man yellow 

    public PacmanBackgroundPanel() {
        setLayout(new GridBagLayout()); // centers children
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();

        // background (dark blue/black gradient)
        GradientPaint gp = new GradientPaint(0, 0, mazeDark, 0, h, Color.BLACK);
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        // simple maze-like border lines
        g2.setColor(mazeBlue);
        g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int margin = 80;
        int innerMargin = 160;

        // outer rectangle
        g2.drawRoundRect(margin, margin, w - 2 * margin, h - 2 * margin, 40, 40);

        // inner rectangle
        g2.drawRoundRect(innerMargin, innerMargin,
                w - 2 * innerMargin, h - 2 * innerMargin, 40, 40);

        // some horizontal maze lines
        g2.drawLine(margin, h / 3, w - margin, h / 3);
        g2.drawLine(margin, 2 * h / 3, w - margin, 2 * h / 3);

        // pellets along center horizontal line
        g2.setColor(pelletDot);
        int pelletY = h / 2;
        int step = 60;
        int radius = 6;
        for (int x = margin + 30; x < w - margin; x += step) {
            g2.fillOval(x - radius, pelletY - radius, radius * 2, radius * 2);
        }

        g2.dispose();
    }
}