module game.catfreedom.asg1 {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires com.almasb.fxgl.all;

    opens game.catfreedom.asg1 to javafx.fxml;
    exports game.catfreedom.asg1;
}