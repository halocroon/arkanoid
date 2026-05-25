import java.awt.*;

public class Paddle {

    int x, y;
    int width, height;

    int speed = 8;

    boolean left, right;

    public Paddle() {
        width = 120;
        height = 15;

        x = (Constants.WINDOW_WIDTH - width) / 2;
        y = Constants.WINDOW_HEIGHT - 60;
    }

    public void update() {

        if (left) {
            x -= speed;
        }

        if (right) {
            x += speed;
        }

        // границы экрана
        if (x < 0) x = 0;
        if (x + width > Constants.WINDOW_WIDTH) {
            x = Constants.WINDOW_WIDTH - width;
        }
    }

    public void draw(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillRect(x, y, width, height);
    }
}