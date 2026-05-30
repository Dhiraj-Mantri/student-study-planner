package de.buw.se;

import javafx.application.Application;
import javafx.stage.Stage;

public class AppGUI extends Application {

    @Override
    public void start(Stage stage) {
        Database.initialize();

        ProfileView profileView = new ProfileView();
        profileView.show(stage);
    }

    public static void main(String[] args) {
        launch();
    }
}