package eepisauto.game;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Entitas mobil rintangan lalu lintas pada mini-game {@link TestDriveGame}.
 * <p>
 * Konsep OOP: <b>Inheritance</b> &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class TrafficCar extends GameEntity {

    private final Color bodyColor;

    public TrafficCar(int lane, double startY, Color bodyColor) {
        super(lane, startY);
        this.bodyColor = bodyColor;
    }

    @Override
    public double getHitboxX(double laneCenterX) {
        return laneCenterX - TestDriveGame.CAR_W / 2.0 + 3.0;
    }

    @Override
    public double getHitboxY() {
        return getY() + 3.0;
    }

    @Override
    public double getHitboxWidth() {
        return TestDriveGame.CAR_W - 6.0;
    }

    @Override
    public double getHitboxHeight() {
        return TestDriveGame.CAR_H - 6.0;
    }

    @Override
    public void render(GraphicsContext g, double laneCenterX) {
        TestDriveGame.drawVehicleBody(g, laneCenterX, getY(), bodyColor, false, false);
    }

    @Override
    public boolean onCollide(TestDriveGame game) {
        return game.handleTrafficCollision();
    }
}
