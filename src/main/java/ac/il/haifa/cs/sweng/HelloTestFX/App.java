package ac.il.haifa.cs.sweng.HelloTestFX;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Part D of the handout: the HelloTestFX example (javafx-archetype-fxml, primary screen only).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        stage.setScene(new Scene(loadFXML("primary"), 640, 480));
        stage.show();
    }

    static Parent loadFXML(String fxml) throws IOException {
        return new FXMLLoader(App.class.getResource(fxml + ".fxml")).load();
    }

    public static void main(String[] args) {
        launch();
    }
}
