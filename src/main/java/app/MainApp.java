package app;

import javafx.application.Application;
import javafx.stage.Stage;
import ui.MainView;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        MainView.show(stage);
    }

    public static void main(String[] args) {
        launch();
    }
}