package com.group.lanfilemanager;

import com.group.lanfilemanager.controller.LoginController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LANFileManager extends Application {
    @Override
    public void start(Stage primaryStage) {
        LoginController loginController = new LoginController();
        Scene scene = new Scene(loginController.getView(), 1200, 750);
        primaryStage.setTitle("LAN FileManager");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}