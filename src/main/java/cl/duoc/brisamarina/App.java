package cl.duoc.brisamarina;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/cl/duoc/brisamarina/view/main-view.fxml")
        );
        Parent root = loader.load();
        Scene scene = new Scene(root, 1000, 620);
        scene.getStylesheets().add(
                getClass().getResource("/cl/duoc/brisamarina/css/estilos.css").toExternalForm()
        );
        stage.setTitle("Hostal Brisa Marina - Reservas");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
