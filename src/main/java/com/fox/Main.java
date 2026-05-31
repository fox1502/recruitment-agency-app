package com.fox;

import com.fox.view.MainMenu;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        MainMenu menu =
              new MainMenu();

        menu.show(stage);
    }

    public static void main(String[] args) {

        launch();
    }

}