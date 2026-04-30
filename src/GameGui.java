import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameGui extends JPanel implements KeyListener, ActionListener {

    // Core systems
    private GameState gameState;
    private Map map;

    // Game loop
    private final int FPS = 60;
    private final int DELAY = 1000 / FPS;
    private Timer timer;
    private long lastTime;

    // Game flags
    private boolean running = false;
    private boolean gameOver = false;
    private boolean firstLoad = true;

    // Paddle
    private double paddleX;
    private final int paddleWidth = 110;
    private final int paddleHeight = 10;
    private final double paddleSpeed = 450;

    // Ball
    private double ballX, ballY;
    private double ballVelX, ballVelY;
    private final int ballSize = 16;
    private final double MAX_BALL_SPEED = 600;

    // Reusable Rectangles for Performance
    private final Rectangle ballRect = new Rectangle();
    private final Rectangle paddleRect = new Rectangle();
    private final Rectangle brickRect = new Rectangle();

    // Input
    private boolean leftPressed = false;
    private boolean rightPressed = false;

    // Bricks
    private int totalBricks;

    public GameGui() {
        gameState = new GameState();
        int rows = 3;
        int cols = 7;
        map = new Map(rows, cols);
        totalBricks = rows * cols;

        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        setDoubleBuffered(true);
        addKeyListener(this);

        timer = new Timer(DELAY, this);
        lastTime = System.nanoTime();
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        if (firstLoad && getWidth() > 0) {
            resetGame();
            firstLoad = false;
        }

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint bg = new GradientPaint(
                0, 0, new Color(10, 10, 20),
                0, getHeight(), Color.BLACK
        );
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        if (map != null) {
            map.draw(g2d, getWidth());
        }

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2d.drawString("Score: " + gameState.getScore(), 20, 25);
        g2d.drawString("Lives: " + gameState.getLives(), getWidth() - 120, 25);
        g2d.drawString("Level: " + gameState.getLevel(), getWidth() / 2 - 40, 25);

        int paddleY = getHeight() - 50;
        g2d.setPaint(new GradientPaint(
                (int) paddleX, paddleY,
                new Color(0, 255, 170),
                (int) paddleX, paddleY + paddleHeight,
                new Color(0, 180, 120)
        ));
        g2d.fillRoundRect((int) paddleX, paddleY, paddleWidth, paddleHeight, 12, 12);

        g2d.setColor(Color.WHITE);
        g2d.fillOval((int) ballX, (int) ballY, ballSize, ballSize);

        if (gameOver) {
            drawCenter(g2d, "Game Over", Color.RED);
        } else if (!running && !gameOver) {
            drawCenter(g2d, "Press Arrow Keys to Start", Color.CYAN);
        }
    }

    private void drawCenter(Graphics2D g, String text, Color color) {
        g.setColor(color);
        g.setFont(new Font("Segoe UI", Font.BOLD, 34));
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g.drawString(text, x, y);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        String subText = gameOver ? "Press ENTER to Restart" : "Use Left/Right to Move";
        g.drawString(subText, (getWidth() - g.getFontMetrics().stringWidth(subText)) / 2, y + 40);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double delta = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;

        if (delta > 0.05) delta = 0.05;

        if (running && !gameOver) {
            updatePhysics(delta);
        }
        repaint();
    }

    private void updatePhysics(double delta) {
        if (leftPressed) paddleX -= paddleSpeed * delta;
        if (rightPressed) paddleX += paddleSpeed * delta;

        if (paddleX < 0) paddleX = 0;
        if (paddleX > getWidth() - paddleWidth) paddleX = getWidth() - paddleWidth;

        ballX += ballVelX * delta;
        ballY += ballVelY * delta;

        ballRect.setBounds((int) ballX, (int) ballY, ballSize, ballSize);
        paddleRect.setBounds((int) paddleX, getHeight() - 50, paddleWidth, paddleHeight);

        if (ballRect.intersects(paddleRect)) {
            double paddleCenter = paddleX + (paddleWidth / 2.0);
            double ballCenter = ballX + (ballSize / 2.0);
            double hitPos = (ballCenter - paddleCenter) / (paddleWidth / 2.0);

            ballVelX = hitPos * 350;
            ballVelY = -Math.abs(ballVelY);
            ballY = getHeight() - 50 - ballSize;
            capBallSpeed();
        }

        checkBrickCollisions();

        if (ballX <= 0) {
            ballVelX = Math.abs(ballVelX);
            ballX = 0;
        } else if (ballX >= getWidth() - ballSize) {
            ballVelX = -Math.abs(ballVelX);
            ballX = getWidth() - ballSize;
        }

        if (ballY <= 0) {
            ballVelY = Math.abs(ballVelY);
            ballY = 0;
        }

        if (ballY > getHeight()) {
            gameState.loseLife();
            if (gameState.isGameOver()) {
                running = false;
                gameOver = true;
            } else {
                resetBall();
            }
        }

        if (totalBricks <= 0) {
            nextLevel();
        }
    }

    private void checkBrickCollisions() {
        int[][] bricks = map.getMap();
        int rows = map.getRows();
        int cols = map.getCols();
        int brickWidth = map.getBrickWidth();
        int brickHeight = map.getBrickHeight();
        int offsetX = (getWidth() - (cols * brickWidth)) / 2;

        boolean collisionHappened = false;
        boolean horizontalCollision = false;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (bricks[i][j] > 0) {
                    int bx = j * brickWidth + offsetX;
                    int by = 80 + i * (brickHeight + 6);
                    brickRect.setBounds(bx, by, brickWidth, brickHeight);

                    if (ballRect.intersects(brickRect)) {
                        map.setBrickValue(0, i, j);
                        totalBricks--;
                        gameState.addScore(5);
                        collisionHappened = true;

                        double ballCenterX = ballX + ballSize / 2.0;
                        double ballCenterY = ballY + ballSize / 2.0;
                        double brickCenterX = bx + brickWidth / 2.0;
                        double brickCenterY = by + brickHeight / 2.0;
                        double dx = ballCenterX - brickCenterX;
                        double dy = ballCenterY - brickCenterY;
                        double absDx = Math.abs(dx);
                        double absDy = Math.abs(dy);

                        if (absDx > absDy) {
                            horizontalCollision = true;
                        } else {
                            horizontalCollision = false;
                        }
                    }
                }
            }
        }

        if (collisionHappened) {
            if (horizontalCollision) {
                ballVelX = -ballVelX;
            } else {
                ballVelY = -ballVelY;
            }
            capBallSpeed();
        }
    }

    private void capBallSpeed() {
        double speed = Math.hypot(ballVelX, ballVelY);
        if (speed > MAX_BALL_SPEED) {
            double ratio = MAX_BALL_SPEED / speed;
            ballVelX *= ratio;
            ballVelY *= ratio;
        }
    }

    private void nextLevel() {
        gameState.nextLevel();
        int level = gameState.getLevel();
        int rows = Math.min(3 + level, 8);
        int cols = 7;

        map = new Map(rows, cols);
        totalBricks = rows * cols;

        double speedFactor = 1.1;
        ballVelX *= speedFactor;
        ballVelY *= speedFactor;
        capBallSpeed();
        resetBall();
    }

    private void resetBall() {
        ballX = getWidth() / 2.0 - (ballSize / 2.0);
        ballY = getHeight() - 60 - ballSize;
        ballVelX = 200;
        ballVelY = -300;
        running = false;
    }

    private void resetGame() {
        gameState.reset();
        int rows = 3;
        int cols = 7;
        map = new Map(rows, cols);
        totalBricks = rows * cols;
        gameOver = false;
        paddleX = (getWidth() - paddleWidth) / 2.0;
        resetBall();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) {
            leftPressed = true;
            if (!gameOver) running = true;
        }
        if (key == KeyEvent.VK_RIGHT) {
            rightPressed = true;
            if (!gameOver) running = true;
        }
        if (key == KeyEvent.VK_ENTER && gameOver) {
            resetGame();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) leftPressed = false;
        if (key == KeyEvent.VK_RIGHT) rightPressed = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}