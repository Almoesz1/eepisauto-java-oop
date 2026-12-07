package eepisauto;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Titik masuk utama (Main Application Class) dari aplikasi JavaFX EEPIS Auto VIP Dealership.
 * <p>
 * Memuat berkas FXML antarmuka ({@code primary.fxml}), mengatur ukuran jendela minimum,
 * dan menginisialisasi panggung utama ({@link Stage}).
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class App extends Application {

    /**
     * Memulai siklus hidup aplikasi JavaFX dan menampilkan jendela utama.
     *
     * @param stage panggung utama yang disediakan runtime JavaFX
     * @throws Exception jika gagal memuat berkas layout primary.fxml
     */
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("primary.fxml"));
        Rectangle2D visual = Screen.getPrimary().getVisualBounds();
        double width = Math.max(920, Math.min(1160, Math.round(visual.getWidth() * 0.76)));
        double height = Math.max(600, Math.min(720, Math.round(visual.getHeight() * 0.80)));

        Scene scene = new Scene(root, width, height);
        stage.setScene(scene);
        stage.setMinWidth(840);
        stage.setMinHeight(540);
        stage.setTitle("EEPIS AUTO VIP v3.0 - Sistem Dealer Terpadu");
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Method main standar untuk mengeksekusi aplikasi JavaFX.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }
}