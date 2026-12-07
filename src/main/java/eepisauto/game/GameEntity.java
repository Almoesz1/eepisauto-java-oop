package eepisauto.game;

import javafx.scene.canvas.GraphicsContext;

/**
 * Superclass abstrak untuk seluruh objek dinamis di lintasan mini-game {@link TestDriveGame}.
 * Menggantikan flag boolean {@code coin} dengan polimorfisme murni ({@link TrafficCar} &amp; {@link CoinPickup}).
 * <p>
 * Konsep OOP: <b>Abstraction</b>, <b>Encapsulation</b>, &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public abstract class GameEntity {

    private final int lane;
    private double y;

    protected GameEntity(int lane, double startY) {
        this.lane = lane;
        this.y = startY;
    }

    public int getLane() {
        return lane;
    }

    public double getY() {
        return y;
    }

    public void advance(double dy) {
        this.y += dy;
    }

    public abstract double getHitboxX(double laneCenterX);

    public abstract double getHitboxY();

    public abstract double getHitboxWidth();

    public abstract double getHitboxHeight();

    /**
     * Memeriksa tumbukan AABB terhadap kotak tabrakan mobil pemain.
     */
    public boolean intersects(double laneCenterX, double px, double py, double pw, double ph) {
        double ex = getHitboxX(laneCenterX);
        double ey = getHitboxY();
        double ew = getHitboxWidth();
        double eh = getHitboxHeight();
        return px < ex + ew && px + pw > ex && py < ey + eh && py + ph > ey;
    }

    /**
     * Menggambar entitas ke JavaFX Canvas secara polimorfis.
     */
    public abstract void render(GraphicsContext g, double laneCenterX);

    /**
     * Menangani efek tumbukan secara polimorfis.
     *
     * @param game instance game aktif
     * @return {@code true} jika entitas harus dihapus dari lintasan setelah tumbukan
     */
    public abstract boolean onCollide(TestDriveGame game);
}
