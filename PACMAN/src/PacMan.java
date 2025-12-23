import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;
import javax.swing.*;


public class PacMan extends JPanel implements ActionListener, KeyListener {

    class Block {
        int x, y, width, height;
        Image image;

        int startX, startY;
        char direction = 'U';
        int velocityX = 0, velocityY = 0;

        Block(Image image, int x, int y, int width, int height) {
            this.image = image;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.startX = x;
            this.startY = y;
        }

        void updateDirection(char direction) {
            char prev = this.direction;
            this.direction = direction;
            updateVelocity();

            x += velocityX;
            y += velocityY;

            for (Block wall : walls) {
                if (collision(this, wall)) {
                    x -= velocityX;
                    y -= velocityY;
                    this.direction = prev;
                    updateVelocity();
                }
            }
        }

        void updateVelocity() {
            velocityX = velocityY = 0;
            if (direction == 'U') velocityY = -tileSize / 4;
            else if (direction == 'D') velocityY = tileSize / 4;
            else if (direction == 'L') velocityX = -tileSize / 4;
            else if (direction == 'R') velocityX = tileSize / 4;
        }

        void reset() {
            x = startX;
            y = startY;
        }
    }

    private final int rowCount = 21;
    private final int columnCount = 19;
    private final int tileSize = 32;
    private final int boardWidth = columnCount * tileSize;
    private final int boardHeight = rowCount * tileSize;

    private double scaleX, scaleY;

    private Image wallImage, blueGhostImage, orangeGhostImage, pinkGhostImage, redGhostImage;
    private Image pacmanUpImage, pacmanDownImage, pacmanLeftImage, pacmanRightImage;

    private final String[] tileMap = {
        "XXXXXXXXXXXXXXXXXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X                 X",
        "X XX X XXXXX X XX X",
        "X    X       X    X",
        "XXXX XXXX XXXX XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXrXX X XXXX",
        "O       bpo       O",
        "XXXX X XXXXX X XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXXXX X XXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X  X     P     X  X",
        "XX X X XXXXX X X XX",
        "X    X   X   X    X",
        "X XXXXXX X XXXXXX X",
        "X                 X",
        "XXXXXXXXXXXXXXXXXXX"
    };

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    Block pacman;

    Timer gameLoop;
    char[] directions = {'U','D','L','R'};
    Random random = new Random();

    int score = 0;
    int lives = 3;
    boolean gameOver = false;
    boolean paused = false;

    PacMan() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setPreferredSize(screen);

        scaleX = screen.getWidth() / boardWidth;
        scaleY = screen.getHeight() / boardHeight;

        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        loadImages();
        loadMap();

        for (Block g : ghosts)
            g.updateDirection(directions[random.nextInt(4)]);

        gameLoop = new Timer(50, this);
        gameLoop.start();
    }

    void loadImages() {
        wallImage = new ImageIcon(getClass().getResource("./wall.png")).getImage();
        blueGhostImage = new ImageIcon(getClass().getResource("./blueGhost.png")).getImage();
        orangeGhostImage = new ImageIcon(getClass().getResource("./orangeGhost.png")).getImage();
        pinkGhostImage = new ImageIcon(getClass().getResource("./pinkGhost.png")).getImage();
        redGhostImage = new ImageIcon(getClass().getResource("./redGhost.png")).getImage();

        pacmanUpImage = new ImageIcon(getClass().getResource("./pacmanUp.png")).getImage();
        pacmanDownImage = new ImageIcon(getClass().getResource("./pacmanDown.png")).getImage();
        pacmanLeftImage = new ImageIcon(getClass().getResource("./pacmanLeft.png")).getImage();
        pacmanRightImage = new ImageIcon(getClass().getResource("./pacmanRight.png")).getImage();
    }

    void loadMap() {
        walls = new HashSet<>();
        foods = new HashSet<>();
        ghosts = new HashSet<>();

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                char ch = tileMap[r].charAt(c);
                int x = c * tileSize;
                int y = r * tileSize;

                if (ch == 'X') walls.add(new Block(wallImage, x, y, tileSize, tileSize));
                else if (ch == ' ') foods.add(new Block(null, x + 14, y + 14, 4, 4));
                else if (ch == 'P') pacman = new Block(pacmanRightImage, x, y, tileSize, tileSize);
                else if (ch == 'b') ghosts.add(new Block(blueGhostImage, x, y, tileSize, tileSize));
                else if (ch == 'o') ghosts.add(new Block(orangeGhostImage, x, y, tileSize, tileSize));
                else if (ch == 'p') ghosts.add(new Block(pinkGhostImage, x, y, tileSize, tileSize));
                else if (ch == 'r') ghosts.add(new Block(redGhostImage, x, y, tileSize, tileSize));
            }
        }
    }

    // helper to center one line of text horizontally
    void drawCenteredString(Graphics2D g2, String text, int y, Font font) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int x = (boardWidth - fm.stringWidth(text)) / 2;
        g2.drawString(text, x, y);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.scale(scaleX, scaleY);
        draw(g2);

        if (paused) {
            g2.setColor(new Color(0,0,0,180));
            g2.fillRect(0,0,boardWidth,boardHeight);

            g2.setColor(Color.YELLOW);
            drawCenteredString(g2, "PAUSED",
                    boardHeight / 2 - 20,
                    new Font("Arial", Font.BOLD, 40));

            g2.setColor(Color.YELLOW);
            drawCenteredString(g2, "Press ESC to Resume",
                    boardHeight / 2 + 15,
                    new Font("Arial", Font.PLAIN, 24));

            g2.setColor(Color.WHITE);
            drawCenteredString(g2, "Press Q to Quit",
                    boardHeight / 2 + 45,
                    new Font("Arial", Font.PLAIN, 20));
        }

        if (gameOver) {
            g2.setColor(new Color(0,0,0,200));
            g2.fillRect(0, 0, boardWidth, boardHeight);

            String line1 = "GAME OVER";
            String line2 = "Press ENTER to Restart";

            g2.setColor(Color.RED);
            drawCenteredString(g2, line1,
                    boardHeight / 2 - 20,
                    new Font("Arial", Font.BOLD, 40));

            g2.setColor(Color.WHITE);
            drawCenteredString(g2, line2,
                    boardHeight / 2 + 15,
                    new Font("Arial", Font.PLAIN, 24));

            g2.setColor(Color.WHITE);
            drawCenteredString(g2, "Press Q to Quit",
                    boardHeight / 2 + 45,
                    new Font("Arial", Font.PLAIN, 20));
        }
    }

    void draw(Graphics g) {
        g.drawImage(pacman.image, pacman.x, pacman.y, pacman.width, pacman.height, null);

        for (Block ghost : ghosts)
            g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height, null);

        for (Block wall : walls)
            g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);

        g.setColor(Color.WHITE);
        for (Block food : foods)
            g.fillRect(food.x, food.y, food.width, food.height);

        g.drawString("x" + lives + " Score: " + score, tileSize/2, tileSize/2);
    }

    public void move() {
        pacman.x += pacman.velocityX;
        pacman.y += pacman.velocityY;

        for (Block wall : walls) {
            if (collision(pacman, wall)) {
                pacman.x -= pacman.velocityX;
                pacman.y -= pacman.velocityY;
                break;
            }
        }

        for (Block ghost : ghosts) {

            if (collision(ghost, pacman)) {
                lives--;
                if (lives == 0) {
                    gameOver = true;
                    return;
                }
                resetPositions();
            }

            if (ghost.y == tileSize * 9 &&
                ghost.direction != 'U' &&
                ghost.direction != 'D') {
                ghost.updateDirection('U');
            }

            ghost.x += ghost.velocityX;
            ghost.y += ghost.velocityY;

            for (Block wall : walls) {
                if (collision(ghost, wall)) {
                    ghost.x -= ghost.velocityX;
                    ghost.y -= ghost.velocityY;
                    ghost.updateDirection(directions[random.nextInt(4)]);
                }
            }
        }

        Block eaten = null;
        for (Block food : foods) {
            if (collision(pacman, food)) {
                eaten = food;
                score += 10;
                break;
            }
        }
        foods.remove(eaten);
    }

    boolean collision(Block a, Block b) {
        return a.x < b.x + b.width &&
               a.x + a.width > b.x &&
               a.y < b.y + b.height &&
               a.y + a.height > b.y;
    }

    void resetPositions() {
        pacman.reset();
        pacman.velocityX = pacman.velocityY = 0;
        for (Block ghost : ghosts) {
            ghost.reset();
            ghost.updateDirection(directions[random.nextInt(4)]);
        }
    }

    // full game reset when pressing ENTER after game over
    void resetGame() {
        score = 0;
        lives = 3;
        gameOver = false;

        loadMap();                       // restore foods, pacman, ghosts

        for (Block g : ghosts) {         // give ghosts new directions
            g.updateDirection(directions[random.nextInt(4)]);
        }

        pacman.velocityX = pacman.velocityY = 0;
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!paused && !gameOver) move();
        repaint();
    }

    @Override
    public void keyReleased(KeyEvent e) {

        // toggle pause (only if not in game over)
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            if (!gameOver) {
                paused = !paused;
            }
            return;
        }

        // quit from pause or game over with Q
        if ((paused || gameOver) && e.getKeyCode() == KeyEvent.VK_Q) {
            System.exit(0);
            return;
        }

        // restart from game over with ENTER
        if (gameOver && e.getKeyCode() == KeyEvent.VK_ENTER) {
            resetGame();
            return;
        }

        if (paused) return;

        if (e.getKeyCode() == KeyEvent.VK_UP) pacman.updateDirection('U');
        else if (e.getKeyCode() == KeyEvent.VK_DOWN) pacman.updateDirection('D');
        else if (e.getKeyCode() == KeyEvent.VK_LEFT) pacman.updateDirection('L');
        else if (e.getKeyCode() == KeyEvent.VK_RIGHT) pacman.updateDirection('R');

        if (pacman.direction == 'U') pacman.image = pacmanUpImage;
        else if (pacman.direction == 'D') pacman.image = pacmanDownImage;
        else if (pacman.direction == 'L') pacman.image = pacmanLeftImage;
        else if (pacman.direction == 'R') pacman.image = pacmanRightImage;
    }

    public void keyPressed(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}
}