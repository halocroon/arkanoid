import java.awt.*;

public class Ball {

    // позиция мяча
    int x, y;

    // скорость по осям
    int dx = 4;
    int dy = -4;

    // размер мяча
    int size = 15;

    public Ball() {
        x = 500;
        y = 300;
    }

    // сброс мяча после проигрыша
    public void reset() {
        x = 500;
        y = 300;
        dx = 4;
        dy = -4;
    }

    // основная логика движения и столкновений
    public void update(Paddle paddle, GamePanel panel) {

        // движение мяча
        x += dx;
        y += dy;

        // столкновение со стенами (левая / правая)
        if (x <= 0 || x + size >= Constants.WINDOW_WIDTH) {
            dx = -dx;
        }

        // столкновение с верхней стеной
        if (y <= 0) {
            dy = -dy;
        }

        // если мяч упал вниз — игра заканчивается
        if (y > Constants.WINDOW_HEIGHT) {
            panel.setGameOver(true);
        }
        //ускорение со временем
        if (Math.abs(dx) < 10) {
            dx += (dx > 0 ? 0.001 : -0.001);
        }

        if (Math.abs(dy) < 10) {
            dy += (dy > 0 ? 0.001 : -0.001);
        }

        // столкновение с платформой
        if (x + size >= paddle.x &&
                x <= paddle.x + paddle.width &&
                y + size >= paddle.y &&
                y <= paddle.y + paddle.height) {

            int paddleCenter = paddle.x + paddle.width / 2;
            int ballCenter = x + size / 2;

            int diff = ballCenter - paddleCenter;


            dx = diff / 10;

            dy = -Math.abs(dy);

            if (dx == 0) dx = 2;
        }
    }

    // отрисовка мяча
    public void draw(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillOval(x, y, size, size);
    }
}