package eepisauto.game;

import eepisauto.contract.IDrivable;
import eepisauto.model.vehicle.DrivingProfile;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Mini-game Test Drive 2D Canvas 60 FPS berbasis polimorfisme penuh.
 * <p>
 * Karakter mobil (akselerasi, top speed, warna, label HUD) dibaca langsung melalui komposisi
 * {@link DrivingProfile} tanpa satu pun pengecekan {@code instanceof}.
 * Seluruh rintangan dan koin dikelola secara polimorfis melalui hierarki {@link GameEntity}.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class TestDriveGame extends StackPane {

    /** Hasil akhir sesi test drive (imutabel). */
    public static final class Result {
        private final int score;
        private final int coins;
        private final int topSpeedKmh;
        private final int livesLeft;
        private final double distanceMeters;
        private final boolean survived;
        private final boolean aborted;

        /**
         * Membangun objek hasil sesi Test Drive 2D.
         *
         * @param score skor akhir pemain
         * @param coins jumlah koin yang berhasil dikumpulkan
         * @param topSpeedKmh kecepatan puncak yang dicapai (km/jam)
         * @param livesLeft sisa nyawa di akhir sesi
         * @param distanceMeters jarak tempuh total dalam meter
         * @param survived {@code true} jika pemain bertahan hingga waktu habis
         * @param aborted {@code true} jika sesi dihentikan manual sebelum selesai
         */
        public Result(
                int score,
                int coins,
                int topSpeedKmh,
                int livesLeft,
                double distanceMeters,
                boolean survived,
                boolean aborted) {
            this.score = score;
            this.coins = coins;
            this.topSpeedKmh = topSpeedKmh;
            this.livesLeft = livesLeft;
            this.distanceMeters = distanceMeters;
            this.survived = survived;
            this.aborted = aborted;
        }

        /** @return skor akhir pemain */
        public int getScore() { return score; }

        /** @return jumlah koin yang berhasil dikumpulkan */
        public int getCoins() { return coins; }

        /** @return kecepatan puncak dalam km/jam */
        public int getTopSpeedKmh() { return topSpeedKmh; }

        /** @return sisa nyawa di akhir sesi */
        public int getLivesLeft() { return livesLeft; }

        /** @return total jarak tempuh dalam meter */
        public double getDistanceMeters() { return distanceMeters; }

        /** @return {@code true} jika pemain menyelesaikan sesi tanpa kehabisan nyawa */
        public boolean isSurvived() { return survived; }

        /** @return {@code true} jika sesi dibatalkan sebelum selesai */
        public boolean isAborted() { return aborted; }
    }

    // ---- Dimensi arena ----
    private static final double W = 640, H = 400;
    private static final int LANES = 3;
    private static final double LANE_W = 96;
    private static final double ROAD_W = LANE_W * LANES;
    private static final double ROAD_X = (W - ROAD_W) / 2;
    static final double CAR_W = 44, CAR_H = 76;
    private static final double PLAYER_Y = H - CAR_H - 26;
    private static final double DURATION = 30;
    private static final double KMH_PER_PX = 0.32;
    private static final int MAX_LIVES = 3;

    // ---- Palet ----
    private static final Color SIDE = Color.web("#f1f5f9");
    private static final Color ROAD = Color.web("#334155");
    private static final Color ROAD_EDGE = Color.web("#f8fafc");
    private static final Color LANE_DASH = Color.rgb(255, 255, 255, 0.55);
    private static final Color TREE_SHADOW = Color.rgb(15, 23, 42, 0.06);
    private static final Color TREE_OUTER = Color.web("#86efac");
    private static final Color TREE_INNER = Color.web("#4ade80");
    private static final Color CAR_SHADOW = Color.rgb(0, 0, 0, 0.25);
    private static final Color CAR_TIRE = Color.web("#0f172a");
    private static final Color CAR_GLASS = Color.rgb(15, 23, 42, 0.78);
    private static final Color CAR_GLOSS = Color.rgb(255, 255, 255, 0.18);
    private static final Color HEADLIGHT_PLAYER = Color.web("#fef9c3");
    private static final Color HEADLIGHT_TRAFFIC = Color.rgb(255, 255, 255, 0.7);
    private static final Color TAILLIGHT = Color.web("#ef4444");
    private static final Color EV_STRIPE = Color.rgb(255, 255, 255, 0.85);
    private static final Color TRACK_BG = Color.web("#e2e8f0");
    private static final Color TIME_BAR = Color.web("#16a34a");
    private static final Color COIN_TEXT = Color.web("#d97706");
    private static final Color COUNTDOWN_BG = Color.rgb(15, 23, 42, 0.45);
    private static final Color COUNTDOWN_SUB = Color.rgb(255, 255, 255, 0.9);
    private static final Color TEXT = Color.web("#0f172a");
    private static final Color MUTED = Color.web("#64748b");
    private static final Color ACCENT = Color.web("#4f46e5");
    private static final Color[] TRAFFIC = {
        Color.web("#94a3b8"), Color.web("#22c55e"), Color.web("#0ea5e9"),
        Color.web("#eab308"), Color.web("#e11d48"), Color.web("#a855f7"), Color.web("#e2e8f0")
    };

    // ---- Font ter-cache agar tidak melakukan lookup FontConfig 60x/detik ----
    private static final Font FONT_LABEL = Font.font("System", FontWeight.BOLD, 11);
    private static final Font FONT_BODY = Font.font("System", FontWeight.NORMAL, 12);
    private static final Font FONT_BODY_14 = Font.font("System", FontWeight.NORMAL, 14);
    private static final Font FONT_TITLE_16 = Font.font("System", FontWeight.BOLD, 16);
    private static final Font FONT_MEDIUM = Font.font("System", FontWeight.BOLD, 20);
    private static final Font FONT_BIG = Font.font("System", FontWeight.BOLD, 34);
    private static final Font FONT_GO = Font.font("System", FontWeight.BOLD, 64);
    private static final Font FONT_COUNTDOWN = Font.font("System", FontWeight.BOLD, 84);

    private final double[] heartX = new double[3];
    private final double[] heartY = new double[3];

    private final IDrivable car;
    private final DrivingProfile profile;
    private final Consumer<Result> onFinish;
    private final Canvas canvas = new Canvas(W, H);
    private final GraphicsContext g = canvas.getGraphicsContext2D();
    private final Random rnd = new Random();
    private final List<GameEntity> entities = new ArrayList<>();
    private final AnimationTimer timer;

    private final double accel;
    private final double maxSpeed;
    private final Color playerColor;

    // State
    private long lastNanos;
    private double countdown, goFlash, timeLeft, speed, roadOffset, spawnTimer, invuln, shake, playerX, score, distance;
    private int targetLane, lives, coins, topSpeed;
    private boolean done;

    /**
     * Menginisialisasi arena Test Drive 2D untuk kendaraan berkontrak {@link IDrivable} tanpa {@code instanceof}.
     *
     * @param car kendaraan peserta uji coba yang menyediakan {@link DrivingProfile}
     * @param onFinish callback penerima {@link Result} saat simulasi berakhir atau dibatalkan
     */
    public TestDriveGame(IDrivable car, Consumer<Result> onFinish) {
        this.car = Objects.requireNonNull(car, "Kendaraan IDrivable tidak boleh null");
        this.profile = Objects.requireNonNull(car.getDrivingProfile(), "DrivingProfile tidak boleh null");
        this.onFinish = Objects.requireNonNull(onFinish, "Callback onFinish tidak boleh null");
        this.accel = profile.getAcceleration();
        this.maxSpeed = profile.getMaxSpeed();
        this.playerColor = Color.web(profile.getBodyHexColor());

        getChildren().add(canvas);
        setPrefSize(W, H);
        setMaxSize(W, H);
        setMinSize(W, H);
        setStyle("-fx-border-color: #cbd5e1; -fx-border-width: 1;");
        setFocusTraversable(true);

        setOnKeyPressed(e -> {
            KeyCode k = e.getCode();
            if (k == KeyCode.LEFT || k == KeyCode.A) {
                steer(-1);
                e.consume();
            } else if (k == KeyCode.RIGHT || k == KeyCode.D) {
                steer(1);
                e.consume();
            } else if (k == KeyCode.ESCAPE) {
                abort();
                e.consume();
            }
        });
        setOnMousePressed(e -> {
            requestFocus();
            steer(e.getX() < W / 2 ? -1 : 1);
        });

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0) {
                    lastNanos = now;
                    return;
                }
                double dt = Math.min(0.05, (now - lastNanos) / 1e9);
                lastNanos = now;
                update(dt);
                if (!done) {
                    render();
                }
            }
        };

        sceneProperty().addListener((obs, o, n) -> {
            if (n == null) timer.stop();
        });
    }

    /**
     * Mereset state simulasi, menampilkan hitungan mundur awal, dan memulai game loop 60 FPS.
     */
    public void start() {
        entities.clear();
        countdown = 3;
        goFlash = 0;
        timeLeft = DURATION;
        speed = 160;
        roadOffset = 0;
        spawnTimer = 0.6;
        invuln = 0;
        shake = 0;
        score = 0;
        distance = 0;
        targetLane = 1;
        playerX = laneX(1);
        lives = MAX_LIVES;
        coins = 0;
        topSpeed = 0;
        done = false;
        lastNanos = 0;
        render();
        timer.start();
        Platform.runLater(this::requestFocus);
    }

    /**
     * Membatalkan sesi Test Drive yang sedang berjalan dan meneruskan hasil berstatus dibatalkan.
     */
    public void abort() {
        if (done) return;
        finish(false, true);
    }

    /**
     * Menghentikan {@link AnimationTimer} secara permanen tanpa memicu callback akhir.
     */
    public void dispose() {
        done = true;
        timer.stop();
    }

    // ---- Package-private collision callbacks invoked polymorphically by GameEntity ----

    void collectCoin() {
        coins++;
        score += 25;
    }

    boolean handleTrafficCollision() {
        if (invuln > 0) return false;
        lives--;
        invuln = 1.4;
        shake = 0.35;
        speed = Math.max(160, speed * 0.6);
        return true;
    }

    // ------------------------------------------------------------------ logic

    private boolean isPlaying() {
        return !done && countdown <= 0;
    }

    private void steer(int dir) {
        if (!isPlaying()) return;
        targetLane = Math.max(0, Math.min(LANES - 1, targetLane + dir));
    }

    private static double laneX(int lane) {
        return ROAD_X + LANE_W * lane + LANE_W / 2;
    }

    private void update(double dt) {
        if (done) return;
        if (shake > 0) shake -= dt;
        if (goFlash > 0) goFlash -= dt;

        if (countdown > 0) {
            countdown -= dt;
            if (countdown <= 0) goFlash = 0.7;
            return;
        }

        timeLeft -= dt;
        if (timeLeft <= 0) {
            timeLeft = 0;
            finish(true, false);
            return;
        }

        speed = Math.min(maxSpeed, speed + accel * dt);
        int kmh = (int) (speed * KMH_PER_PX);
        topSpeed = Math.max(topSpeed, kmh);
        distance += kmh / 3.6 * dt;
        score += speed * dt * 0.05;
        roadOffset += speed * dt;
        if (invuln > 0) invuln -= dt;

        playerX += (laneX(targetLane) - playerX) * Math.min(1, dt * 14);

        // Spawn entitas polimorfis (TrafficCar & CoinPickup)
        spawnTimer -= dt;
        if (spawnTimer <= 0) {
            int carLane = rnd.nextInt(LANES);
            entities.add(new TrafficCar(carLane, -CAR_H, TRAFFIC[rnd.nextInt(TRAFFIC.length)]));
            if (rnd.nextDouble() < 0.45) {
                int coinLane = (carLane + 1 + rnd.nextInt(LANES - 1)) % LANES;
                entities.add(new CoinPickup(coinLane, -CAR_H));
            }
            spawnTimer = Math.max(0.42, 1.1 - (speed - 160) / 900);
        }

        double move = speed * 0.55 * dt;
        double px = playerX - CAR_W / 2 + 5;
        double py = PLAYER_Y + 6;
        double pw = CAR_W - 10;
        double ph = CAR_H - 12;

        boolean fatalCollision = false;
        Iterator<GameEntity> it = entities.iterator();
        while (it.hasNext() && !done) {
            GameEntity e = it.next();
            e.advance(move);
            if (e.getY() > H + 20) {
                it.remove();
                continue;
            }
            if (e.intersects(laneX(e.getLane()), px, py, pw, ph)) {
                if (e.onCollide(this)) {
                    it.remove();
                    if (lives <= 0) {
                        fatalCollision = true;
                        break;
                    }
                }
            }
        }
        if (fatalCollision) {
            finish(false, false);
        }
    }

    private void finish(boolean survived, boolean aborted) {
        done = true;
        timer.stop();
        render();
        Result r = new Result((int) score, coins, topSpeed, Math.max(0, lives), distance, survived, aborted);
        Platform.runLater(() -> onFinish.accept(r));
    }

    // ---------------------------------------------------------------- render

    private void render() {
        g.save();
        if (shake > 0) g.translate((rnd.nextDouble() - 0.5) * 10, (rnd.nextDouble() - 0.5) * 10);

        g.setFill(SIDE);
        g.fillRect(-10, -10, W + 20, H + 20);
        drawTrees();

        g.setFill(ROAD);
        g.fillRect(ROAD_X, -10, ROAD_W, H + 20);
        g.setFill(ROAD_EDGE);
        g.fillRect(ROAD_X + 4, -10, 3, H + 20);
        g.fillRect(ROAD_X + ROAD_W - 7, -10, 3, H + 20);

        g.setFill(LANE_DASH);
        double period = 44, off = roadOffset % period;
        for (int l = 1; l < LANES; l++) {
            double x = ROAD_X + LANE_W * l - 2;
            for (double y = -period + off; y < H; y += period) {
                g.fillRect(x, y, 4, 24);
            }
        }

        // Render entitas secara polimorfis
        for (GameEntity e : entities) {
            e.render(g, laneX(e.getLane()));
        }

        boolean blinkHidden = invuln > 0 && ((int) (invuln * 10)) % 2 == 0;
        if (!blinkHidden) {
            drawVehicleBody(g, playerX, PLAYER_Y, playerColor, true, profile.hasElectricAccent());
        }

        g.restore();

        drawHud();

        if (shake > 0) {
            g.setFill(Color.rgb(220, 38, 38, 0.18 * (shake / 0.35)));
            g.fillRect(0, 0, W, H);
        }
        if (countdown > 0 && !done) drawCountdown();
        else if (goFlash > 0) drawCenterText("GO!", Color.rgb(255, 255, 255, Math.min(1, goFlash * 2)), FONT_GO);
    }

    private void drawTrees() {
        double spacing = 70;
        double off = roadOffset % spacing;
        for (int i = -1; i < H / spacing + 2; i++) {
            double y = i * spacing + off;
            long idx = (long) Math.floor((roadOffset - off) / spacing) - i;
            drawTree(ROAD_X - 18 - Math.floorMod(idx * 37, 9), y);
            drawTree(ROAD_X + ROAD_W + 18 + Math.floorMod(idx * 53, 9), y + 30);
        }
    }

    private void drawTree(double x, double y) {
        g.setFill(TREE_SHADOW);
        g.fillOval(x - 12, y + 6, 26, 10);
        g.setFill(TREE_OUTER);
        g.fillOval(x - 12, y - 12, 24, 24);
        g.setFill(TREE_INNER);
        g.fillOval(x - 7, y - 9, 13, 13);
    }

    static void drawVehicleBody(
            GraphicsContext g, double cx, double y, Color body, boolean player, boolean electricAccent) {
        double x = cx - CAR_W / 2;
        g.setFill(CAR_SHADOW);
        g.fillRoundRect(x + 3, y + 5, CAR_W, CAR_H, 16, 16);
        g.setFill(CAR_TIRE);
        g.fillRect(x - 3, y + 12, 6, 16);
        g.fillRect(x + CAR_W - 3, y + 12, 6, 16);
        g.fillRect(x - 3, y + CAR_H - 26, 6, 16);
        g.fillRect(x + CAR_W - 3, y + CAR_H - 26, 6, 16);
        g.setFill(body);
        g.fillRoundRect(x, y, CAR_W, CAR_H, 16, 16);
        g.setFill(CAR_GLASS);
        g.fillRoundRect(x + 6, y + 18, CAR_W - 12, 15, 6, 6);
        g.fillRoundRect(x + 7, y + CAR_H - 20, CAR_W - 14, 9, 5, 5);
        g.setFill(CAR_GLOSS);
        g.fillRect(x + 8, y + 36, CAR_W - 16, 18);
        g.setFill(player ? HEADLIGHT_PLAYER : HEADLIGHT_TRAFFIC);
        g.fillRect(x + 5, y + 2, 9, 4);
        g.fillRect(x + CAR_W - 14, y + 2, 9, 4);
        if (player) {
            g.setFill(TAILLIGHT);
            g.fillRect(x + 5, y + CAR_H - 5, 9, 3);
            g.fillRect(x + CAR_W - 14, y + CAR_H - 5, 9, 3);
            if (electricAccent) {
                g.setFill(EV_STRIPE);
                g.fillRect(cx - 1.5, y + 6, 3, 10);
            }
        }
    }

    private void drawHud() {
        g.setTextBaseline(VPos.TOP);

        double lx = 20;
        g.setTextAlign(TextAlignment.LEFT);
        g.setFill(MUTED);
        g.setFont(FONT_LABEL);
        g.fillText("KECEPATAN", lx, 22);
        g.setFill(TEXT);
        g.setFont(FONT_BIG);
        g.fillText(String.valueOf(countdown > 0 ? 0 : (int) (speed * KMH_PER_PX)), lx, 36);
        g.setFill(MUTED);
        g.setFont(FONT_BODY);
        g.fillText("km/h", lx, 76);

        double ratio = countdown > 0 ? 0 : speed / maxSpeed;
        g.setFill(TRACK_BG);
        g.fillRoundRect(lx, 98, 120, 6, 6, 6);
        g.setFill(ACCENT);
        g.fillRoundRect(lx, 98, 120 * ratio, 6, 6, 6);

        g.setFill(MUTED);
        g.setFont(FONT_LABEL);
        g.fillText("NYAWA", lx, 124);
        for (int i = 0; i < MAX_LIVES; i++) {
            g.setFill(i < lives ? TAILLIGHT : TRACK_BG);
            drawHeart(lx + i * 24 + 9, 148);
        }

        g.setFill(MUTED);
        g.setFont(FONT_LABEL);
        g.fillText(profile.getHudModeLabel(), lx, H - 58);
        g.setFill(TEXT);
        g.setFont(FONT_BODY);
        g.fillText(profile.getHudTraitLabel(), lx, H - 42);

        double rx = W - 20;
        g.setTextAlign(TextAlignment.RIGHT);
        g.setFill(MUTED);
        g.setFont(FONT_LABEL);
        g.fillText("SKOR", rx, 22);
        g.setFill(TEXT);
        g.setFont(FONT_BIG);
        g.fillText(String.valueOf((int) score), rx, 36);

        g.setFill(MUTED);
        g.setFont(FONT_LABEL);
        g.fillText("WAKTU", rx, 98);
        g.setFill(TEXT);
        g.setFont(FONT_MEDIUM);
        g.fillText(String.format("0:%02d", (int) Math.ceil(timeLeft)), rx, 112);
        g.setFill(TRACK_BG);
        g.fillRoundRect(rx - 120, 142, 120, 6, 6, 6);
        g.setFill(TIME_BAR);
        double tw = 120 * (timeLeft / DURATION);
        g.fillRoundRect(rx - tw, 142, tw, 6, 6, 6);

        g.setFill(MUTED);
        g.setFont(FONT_LABEL);
        g.fillText("KOIN", rx, 166);
        g.setFill(COIN_TEXT);
        g.setFont(FONT_MEDIUM);
        g.fillText("× " + coins, rx, 180);

        g.setFill(MUTED);
        g.setFont(FONT_LABEL);
        g.fillText("JARAK", rx, H - 58);
        g.setFill(TEXT);
        g.setFont(FONT_BODY);
        g.fillText(String.format("%.0f m", distance), rx, H - 42);
    }

    private void drawHeart(double cx, double cy) {
        g.fillOval(cx - 9, cy - 7, 10, 10);
        g.fillOval(cx - 1, cy - 7, 10, 10);
        heartX[0] = cx - 9;
        heartX[1] = cx + 9;
        heartX[2] = cx;
        heartY[0] = cy - 1;
        heartY[1] = cy - 1;
        heartY[2] = cy + 9;
        g.fillPolygon(heartX, heartY, 3);
    }

    private void drawCountdown() {
        g.setFill(COUNTDOWN_BG);
        g.fillRect(0, 0, W, H);
        drawCenterText(String.valueOf((int) Math.ceil(countdown)), Color.WHITE, FONT_COUNTDOWN);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.setFill(COUNTDOWN_SUB);
        g.setFont(FONT_BODY_14);
        g.fillText("← →  atau  A / D  untuk pindah jalur", W / 2, H / 2 + 64);
        g.fillText("Hindari mobil lain · Kumpulkan koin · Bertahan 30 detik", W / 2, H / 2 + 86);
        g.setFont(FONT_TITLE_16);
        g.fillText(car.getFullName(), W / 2, H / 2 - 70);
    }

    private void drawCenterText(String text, Color color, Font font) {
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.setFont(font);
        g.setFill(Color.rgb(0, 0, 0, 0.25 * color.getOpacity()));
        g.fillText(text, W / 2 + 2, H / 2 + 3);
        g.setFill(color);
        g.fillText(text, W / 2, H / 2);
    }
}
