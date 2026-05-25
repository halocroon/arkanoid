import java.awt.*;

public class Brick {

    // позиция блока
    int x, y;

    // размер блока
    int width = 80;
    int height = 30;

    // жив ли блок
    boolean alive = true;

    public Brick(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // отрисовка блока
    public void draw(Graphics g) {

        if (!alive) return;

        g.setColor(Color.ORANGE);
        g.fillRect(x, y, width, height);

        // обводка
        g.setColor(Color.BLACK);
        g.drawRect(x, y, width, height);
    }

    // проверка столкновения с мячом
    public boolean checkCollision(Ball ball) {

        if (!alive) return false;

        boolean hit =
                ball.x + ball.size >= x &&
                        ball.x <= x + width &&
                        ball.y + ball.size >= y &&
                        ball.y <= y + height;

        if (hit) {
            alive = false;
        }

        return hit;
    }
}