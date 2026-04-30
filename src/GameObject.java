import java.awt.*;

public abstract class GameObject {

    private double x, y;
    private int width, height;
    private double velX, velY;
    private boolean active;

    public GameObject(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.velX = 0;
        this.velY = 0;
        this.active = true;
    }

    public abstract void update(double delta);
    public abstract void draw(Graphics2D g);

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public boolean intersects(GameObject other) {
        if (other == null) return false;
        return this.getBounds().intersects(other.getBounds());
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setVelocity(double vx, double vy) {
        this.velX = vx;
        this.velY = vy;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public double getVelX() {
        return velX;
    }

    public double getVelY() {
        return velY;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void deactivate() {
        this.active = false;
    }

    public void reactivate() {
        this.active = true;
    }
}