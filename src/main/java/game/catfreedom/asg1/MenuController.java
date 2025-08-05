package game.catfreedom.asg1;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;

public class MenuController {
    @FXML
    private Label homeScreen;

    @FXML
    protected void onPlayButtonClicked(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Game.fxml"));
        Parent gameRoot = loader.load();

        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Scene gameScene = new Scene(gameRoot);
        stage.setScene(gameScene);
        stage.show();
    }
}