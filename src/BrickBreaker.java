import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BrickBreaker extends JPanel implements KeyListener, ActionListener {

    private GameState gameState;
    private Map map;

    private boolean running = false;
    private boolean gameOver = false;
    private boolean levelCleared = false;
    private int totalBricks;

    private final int FPS = 60;
    private final int DELAY = 1000 / FPS;
    private Timer timer;
    private long lastTime;

    private double paddleX;
    private final int paddleWidth = 110;
    private final int paddleHeight = 10;
    private final double paddleSpeed = 480;

    private double ballX, ballY;
    private double ballVelX, ballVelY;
    private final int ballSize = 16;
    private final double MAX_BALL_SPEED = 650;

    private final Rectangle ballRect = new Rectangle();
    private final Rectangle paddleRect = new Rectangle();
    private final Rectangle brickRect = new Rectangle();

    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean sizeInitialized = false;

    public BrickBreaker() {
        gameState = new GameState();
        initGame();

        setFocusable(true);
        setDoubleBuffered(true);
        addKeyListener(this);

        timer = new Timer(DELAY, this);
        lastTime = System.nanoTime();
        timer.start();
    }

    private void initGame() {
        int level = gameState.getLevel();
        int rows = Math.min(3 + level, 8);
        int cols = 7;

        map = new Map(rows, cols);
        totalBricks = rows * cols;

        double baseSpeed = 200 + (level * 10);
        ballVelX = baseSpeed;
        ballVelY = -(baseSpeed + 80);
        capBallSpeed();

        running = false;
        levelCleared = false;
        gameOver = false;
    }

    private void capBallSpeed() {
        double speed = Math.hypot(ballVelX, ballVelY);
        if (speed > MAX_BALL_SPEED) {
            double ratio = MAX_BALL_SPEED / speed;
            ballVelX *= ratio;
            ballVelY *= ratio;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        if (!sizeInitialized && getWidth() > 0 && getHeight() > 0) {
            resetBallPosition();
            paddleX = (getWidth() - paddleWidth) / 2.0;
            sizeInitialized = true;
        }

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint bg = new GradientPaint(0, 0, new Color(15, 15, 30), 0, getHeight(), Color.BLACK);
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        map.draw(g2d, getWidth());

        int paddleY = getHeight() - 50;
        g2d.setPaint(new GradientPaint((int) paddleX, paddleY, new Color(0, 255, 170),
                (int) paddleX, paddleY + paddleHeight, new Color(0, 180, 120)));
        g2d.fillRoundRect((int) paddleX, paddleY, paddleWidth, paddleHeight, 12, 12);

        g2d.setColor(Color.WHITE);
        g2d.fillOval((int) ballX, (int) ballY, ballSize, ballSize);

        renderUI(g2d);
    }

    private void renderUI(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2d.drawString("Score: " + gameState.getScore(), 20, 25);
        g2d.drawString("Lives: " + gameState.getLives(), getWidth() - 120, 25);
        g2d.drawString("Level: " + gameState.getLevel(), getWidth() / 2 - 30, 25);

        if (gameOver) {
            drawStatusMessage(g2d, "GAME OVER", Color.RED);
        } else if (levelCleared) {
            drawStatusMessage(g2d, "LEVEL CLEARED", new Color(0, 255, 150));
        } else if (!running) {
            drawStatusMessage(g2d, "PRESS ARROWS TO START", Color.CYAN);
        }
    }

    private void drawStatusMessage(Graphics2D g, String text, Color color) {
        g.setColor(color);
        g.setFont(new Font("Segoe UI", Font.BOLD, 32));
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g.drawString(text, x, y);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        String sub = "Press ENTER to Continue";
        g.drawString(sub, (getWidth() - g.getFontMetrics().stringWidth(sub)) / 2, y + 40);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double delta = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;

        if (running && !gameOver && !levelCleared) {
            updatePhysics(delta);
        }
        repaint();
    }

    private void updatePhysics(double delta) {
        if (delta > 0.05) delta = 0.05;

        if (leftPressed) paddleX -= paddleSpeed * delta;
        if (rightPressed) paddleX += paddleSpeed * delta;
        paddleX = Math.max(0, Math.min(paddleX, getWidth() - paddleWidth));

        ballX += ballVelX * delta;
        ballY += ballVelY * delta;

        ballRect.setBounds((int) ballX, (int) ballY, ballSize, ballSize);
        paddleRect.setBounds((int) paddleX, getHeight() - 50, paddleWidth, paddleHeight);

        if (ballRect.intersects(paddleRect)) {
            double hit = ((ballX + ballSize / 2.0) - (paddleX + paddleWidth / 2.0)) / (paddleWidth / 2.0);
            ballVelX = hit * 350;
            ballVelY = -Math.abs(ballVelY);
            ballY = getHeight() - 50 - ballSize;
            capBallSpeed();
        }

        checkBrickCollision();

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
                gameOver = true;
                running = false;
            } else {
                resetBallAndVelocity();
                running = false;
            }
        }
    }

    private void checkBrickCollision() {
        int rows = map.getRows();
        int cols = map.getCols();
        int brickWidth = (getWidth() - 2 * map.getSidePadding() - (cols - 1) * map.getGap()) / cols;
        int brickHeight = map.getBrickHeight();
        int startX = map.getSidePadding();

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (map.getMap()[i][j] > 0) {
                    int bx = startX + j * (brickWidth + map.getGap());
                    int by = map.getTopOffset() + i * (brickHeight + map.getGap());
                    brickRect.setBounds(bx, by, brickWidth, brickHeight);

                    if (ballRect.intersects(brickRect)) {
                        map.setBrickValue(0, i, j);
                        totalBricks--;
                        gameState.addScore(10);

                        double ballCenterX = ballX + ballSize / 2.0;
                        double ballCenterY = ballY + ballSize / 2.0;
                        double brickCenterX = bx + brickWidth / 2.0;
                        double brickCenterY = by + brickHeight / 2.0;
                        double dx = ballCenterX - brickCenterX;
                        double dy = ballCenterY - brickCenterY;

                        if (Math.abs(dx) > Math.abs(dy)) {
                            ballVelX = -ballVelX;
                        } else {
                            ballVelY = -ballVelY;
                        }
                        capBallSpeed();

                        if (totalBricks <= 0) {
                            levelCleared = true;
                        }
                        return;
                    }
                }
            }
        }
    }

    private void resetBallPosition() {
        if (getWidth() == 0 || getHeight() == 0) return;
        ballX = getWidth() / 2.0 - (ballSize / 2.0);
        ballY = getHeight() - 70 - ballSize;
    }

    private void resetBallAndVelocity() {
        resetBallPosition();
        int level = gameState.getLevel();
        double baseSpeed = 200 + (level * 10);
        ballVelX = baseSpeed;
        ballVelY = -(baseSpeed + 80);
        capBallSpeed();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) {
            leftPressed = true;
            if (!gameOver && !levelCleared) running = true;
        }
        if (key == KeyEvent.VK_RIGHT) {
            rightPressed = true;
            if (!gameOver && !levelCleared) running = true;
        }
        if (key == KeyEvent.VK_ENTER) {
            if (gameOver) {
                gameState.reset();
                initGame();
                resetBallAndVelocity();
                paddleX = (getWidth() - paddleWidth) / 2.0;
                sizeInitialized = true;
                gameOver = false;
                running = false;
            } else if (levelCleared) {
                gameState.nextLevel();
                initGame();
                resetBallAndVelocity();
                paddleX = (getWidth() - paddleWidth) / 2.0;
                levelCleared = false;
                running = false;
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) leftPressed = false;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) rightPressed = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}