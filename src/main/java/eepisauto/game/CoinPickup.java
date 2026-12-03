package eepisauto.game;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Entitas koin bonus pada mini-game {@link TestDriveGame} yang memberikan tambahan skor dan saldo.
 * <p>
 * Konsep OOP: <b>Inheritance</b> &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class CoinPickup extends GameEntity {

    private static final Color SHADOW = Color.rgb(0, 0, 0, 0.2);
    private static final Color RING = Color.web("#f59e0b");
    private static final Color INNER = Color.web("#fcd34d");
    private static final Color SYMBOL = Color.web("#b45309");
    private static final Font SYMBOL_FONT = Font.font("System", FontWeight.BOLD, 11);

    public CoinPickup(int lane, double startY) {
        super(lane, startY);
    }

    @Override
    public double getHitboxX(double laneCenterX) {
        return laneCenterX - 12.0;
    }

    @Override
    public double getHitboxY() {
        return getY() + TestDriveGame.CAR_H / 2.0 - 12.0;
    }

    @Override
    public double getHitboxWidth() {
        return 24.0;
    }

    @Override
    public double getHitboxHeight() {
        return 24.0;
    }

    @Override
    public void render(GraphicsContext g, double laneCenterX) {
        double cy = getY() + TestDriveGame.CAR_H / 2.0;
        g.setFill(SHADOW);
        g.fillOval(laneCenterX - 11, cy - 8, 24, 24);
        g.setFill(RING);
        g.fillOval(laneCenterX - 12, cy - 12, 24, 24);
        g.setFill(INNER);
        g.fillOval(laneCenterX - 8, cy - 8, 16, 16);
        g.setFill(SYMBOL);
        g.setFont(SYMBOL_FONT);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText("$", laneCenterX, cy);
    }

    @Override
    public boolean onCollide(TestDriveGame game) {
        game.collectCoin();
        return true;
    }
}
