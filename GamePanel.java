import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel implements Runnable {

    //GAME LOOP
    private Thread gameThread;
    private boolean running = false;

    //OBJECTS
    private Paddle paddle;
    private Ball ball;
    private Brick[] bricks;

    //STATE
    private boolean paused = false;
    private boolean gameOver = false;
    private boolean win = false;

    //SCORE
    private int score = 0;

    public GamePanel() {

        setPreferredSize(new Dimension(
                Constants.WINDOW_WIDTH,
                Constants.WINDOW_HEIGHT
        ));

        setBackground(Color.BLACK);

        setFocusable(true);
        requestFocus();

        addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                switch (e.getKeyCode()) {

                    case KeyEvent.VK_A:
                        paddle.left = true;
                        break;

                    case KeyEvent.VK_D:
                        paddle.right = true;
                        break;

                    case KeyEvent.VK_P:
                        paused = !paused;
                        break;

                    case KeyEvent.VK_R:
                        resetGame();
                        break;

                    case KeyEvent.VK_ESCAPE:
                        System.exit(0);
                        break;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {

                switch (e.getKeyCode()) {

                    case KeyEvent.VK_A:
                        paddle.left = false;
                        break;

                    case KeyEvent.VK_D:
                        paddle.right = false;
                        break;
                }
            }
        });

        startGameThread();
    }

    //START
    private void startGameThread() {

        paddle = new Paddle();
        ball = new Ball();

        createBricks();

        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    //GAME LOOP
    @Override
    public void run() {

        while (running) {

            update();
            repaint();

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    //UPDATE
    private void update() {

        if (paused || gameOver || win) return;

        paddle.update();
        ball.update(paddle, this);

        // collision with bricks
        for (Brick brick : bricks) {

            if (brick != null && brick.checkCollision(ball)) {
                ball.dy = -ball.dy;
                addScore(3);
                break;
            }
        }

        // WIN CHECK
        boolean allDead = true;

        for (Brick b : bricks) {
            if (b != null && b.alive) {
                allDead = false;
                break;
            }
        }

        if (allDead) {
            win = true;
        }
    }

    // RESET
    private void resetGame() {

        paddle = new Paddle();
        ball.reset();

        createBricks();

        score = 0;
        gameOver = false;
        win = false;
        paused = false;
    }

    // BRICKS
    private void createBricks() {

        bricks = new Brick[40];

        int index = 0;

        int startX = 80;
        int startY = 50;

        int gap = 10;

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 10; col++) {

                int x = startX + col * (80 + gap);
                int y = startY + row * (30 + gap);

                bricks[index++] = new Brick(x, y);
            }
        }
    }

    //SCORE
    public void addScore(int value) {
        score += value;
    }

    //GAME OVER FROM BALL
    public void setGameOver(boolean value) {
        if (!win) {
            gameOver = value;
        }
    }

    //DRAW
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        //BRICKS
        if (bricks != null) {
            for (Brick brick : bricks) {
                if (brick != null) {
                    brick.draw(g);
                }
            }
        }

        //GAME OBJECTS
        paddle.draw(g);
        ball.draw(g);

        //SCORE
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, Constants.WINDOW_WIDTH - 120, 30);

        // TITLE
        if (!gameOver && !win) {

            String text = "ARKANOID";
            Font font = new Font("Arial", Font.BOLD, 50);
            g.setFont(font);

            FontMetrics fm = g.getFontMetrics();
            int x = (Constants.WINDOW_WIDTH - fm.stringWidth(text)) / 2;
            int y = 120;

            g.setColor(new Color(180, 0, 255));
            g.drawString(text, x, y);

            g.setColor(new Color(120, 0, 200));
            g.drawString(text, x + 2, y + 2);
        }

        //GAME OVER
        if (gameOver) {

            // затемнение экрана
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);

            // рамка окна
            g.setColor(new Color(180, 0, 255));
            g.drawRoundRect(300, 200, 400, 300, 20, 20);

            // заголовок
            String title = "GAME OVER";
            g.setFont(new Font("Arial", Font.BOLD, 50));

            FontMetrics fm = g.getFontMetrics();
            int x = (Constants.WINDOW_WIDTH - fm.stringWidth(title)) / 2;

            g.setColor(Color.RED);
            g.drawString(title, x, 280);

            // кнопка рестарта
            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.setColor(Color.WHITE);
            g.drawString("Press R to Restart", x + 10, 330);

            // управление
            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.setColor(new Color(200, 200, 200));

            g.drawString("A / D - Move paddle", x + 10, 370);
            g.drawString("P - Pause game", x + 10, 390);
            g.drawString("R - Restart", x + 10, 410);
            g.drawString("ESC - Exit", x + 10, 430);
        }

        //WIN
        if (win) {

            long time = System.currentTimeMillis();

            float scale = 1.0f + (float)Math.sin(time * 0.005) * 0.1f;

            String text = "YOU WIN";

            g.setColor(new Color(0, 255, 100));
            g.setFont(new Font("Arial", Font.BOLD, (int)(60 * scale)));

            FontMetrics fm = g.getFontMetrics();
            int x = (Constants.WINDOW_WIDTH - fm.stringWidth(text)) / 2;
            int y = Constants.WINDOW_HEIGHT / 2;

            g.drawString(text, x, y);

            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press R to Restart", x + 40, y + 60);
        }
    }
}