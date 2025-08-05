package game.catfreedom.asg1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;

import java.io.IOException;

public class CatFreedom extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(CatFreedom.class.getResource("mainMenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load());


        stage.setTitle("Cat Freedom!");
        stage.setScene(scene);
        stage.setWidth(1800);
        stage.setHeight(1000);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}