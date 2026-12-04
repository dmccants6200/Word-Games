package com.wordgames;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.IOException;

/**
 * Default constructor for App class.
 */
public class App extends Application {
    /** 
     * Initializes the main game window.
     * 
     * @param primaryStage the Stage the game will start on
     * @throws IOException handles errors.
     */
    @Override
    public void start(@SuppressWarnings("exports") Stage primaryStage) throws IOException {
        // Change application icon to a custom one
        Image icon = new Image(getClass().getResourceAsStream("/com/wordgames/images/WordGamesIcon.png"));
        primaryStage.getIcons().add(icon);
        
        // Load main menu
        FXMLLoader mainUI = new FXMLLoader(App.class.getResource("UI.fxml"));
        Scene scene = new Scene(mainUI.load(), 1280, 720);
        
        // Ensure application closes when window is closed
        primaryStage.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent event) {
                try {
                    Platform.exit();
                    System.exit(0);
                    stop();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        // Toggle fullscreen when F11 is pressed
        primaryStage.addEventHandler(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                if (KeyCode.F11.equals(event.getCode()))
                    primaryStage.setFullScreen(!primaryStage.isFullScreen());
            }
        });

        // Customize window before displaying
        primaryStage.setFullScreenExitHint("Press F11 to enter and exit fullscreen");
        primaryStage.setFullScreen(true);
        primaryStage.setTitle("Word Games");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /** 
     * Runs the game.
     * 
     * @param args provided launch arguments
     */
    public static void main(String[] args) {
        launch();
    }
}