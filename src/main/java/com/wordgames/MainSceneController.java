package com.wordgames;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import javafx.beans.property.SimpleStringProperty;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/** 
 * Main controller for main menu UI.
 */
public class MainSceneController {
    /** 
     * Current selected difficulty.
     */
    public int DIFFICULTY;

    @FXML
    private Pane background;

    @FXML
    private Button continueButton, muteButton;

    @FXML
    private BorderPane difficultyMenu, titleScreen, gameSelectMenu, themesPane, leaderboardPane, creditsPane;

    @FXML
    private RadioButton easyButton, mediumButton;

    @FXML
    private VBox themes;

    @FXML
    private TableView<String[]> wordLadderTable, jumbleTable;

    @FXML
    private TableColumn<String[], String> wordLadderNames, jumbleNames;

    @FXML
    private TableColumn<String[], Integer> wordLadderScores, jumbleScores;

    /** 
     * Closes title screen.
     */
    @FXML
    void closeTitleScreen() {
        titleScreen.setVisible(false);
        difficultyMenu.setVisible(true);
    }

    /** 
     * Opens game selection menu.
     */
    @FXML
    void openGameSelect() {
        DIFFICULTY = easyButton.isSelected() ? 0 : (mediumButton.isSelected() ? 1 : 2); // Change difficulty based on selected button

        difficultyMenu.setVisible(false);
        gameSelectMenu.setVisible(true);
    }

    /** 
     * Opens title screen.
     */
    @FXML
    void openTitleScreen() {
        titleScreen.setVisible(true);
        difficultyMenu.setVisible(false);
        leaderboardPane.setVisible(false);
        themesPane.setVisible(false);
        creditsPane.setVisible(false);
    }

    /** 
     * Opens difficulty selection.
     */
    @FXML
    void openDifficultySelect() {
        gameSelectMenu.setVisible(false);
        difficultyMenu.setVisible(true);
    }

    /** 
     * Opens theme selection.
     */
    @FXML
    void openThemeSelect() {
        titleScreen.setVisible(false);
        themesPane.setVisible(true);
    }

    /** 
     * Opens leaderboard view.
     */
    @FXML
    void openLeaderboards() {
        titleScreen.setVisible(false);
        leaderboardPane.setVisible(true);
    }

     /** 
      * Opens credits list.
      */
     @FXML
    void openCredits() {
        titleScreen.setVisible(false);
        creditsPane.setVisible(true);
    }

    @FXML
    void quitGame(ActionEvent event) {
        try {
            Platform.exit();
            System.exit(0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Mutes or unmutes the music.
    */
    @FXML
    void muteMusic() {
        muteButton.setText((Theme.muted ? "Mute" : "Unmute") + " Music");
        Theme.toggleMute();
    }

    /** 
     * Changes text of continue button based on selected difficulty.
     */
    @FXML
    void setDifficulty() {
        continueButton.setText("Continue on " + (easyButton.isSelected() ? "Easy" : (mediumButton.isSelected() ? "Medium" : "Hard")));
    }
    
    /** 
     * Initializes background and music, leaderboards, and theme buttons.
     */
    public void initialize() {
        Theme.setTheme(Theme.currentTheme, background, false);
        muteButton.setText((Theme.muted ? "Unmute" : "Mute") + " Music");

        // Handle theme button presses
        for (Node button : themes.getChildren())
            ((Button)button).setOnAction(event -> {
                Theme.setTheme(((Button)button).getText(), background, true);
                muteButton.setText("Mute Music");
            });

        // Make it so that columns cannot be dragged
        wordLadderTable.getColumns().forEach(column -> column.setReorderable(false));
        jumbleTable.getColumns().forEach(column -> column.setReorderable(false));

        Node wordLadderRow = (Node) wordLadderTable.lookup("TableHeaderRow");

        if (wordLadderRow != null)
            wordLadderRow.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> e.consume());

        Node jumbleRow = (Node) jumbleTable.lookup("TableHeaderRow");

        if (jumbleRow != null)
            jumbleRow.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> e.consume());

        wordLadderNames.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
        wordLadderScores.setCellValueFactory(data -> new SimpleIntegerProperty(Integer.parseInt(data.getValue()[1])).asObject());
        jumbleNames.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
        jumbleScores.setCellValueFactory(data -> new SimpleIntegerProperty(Integer.parseInt(data.getValue()[1])).asObject());

        ObservableList<String[]> wordLadderData = FXCollections.observableArrayList();
        ObservableList<String[]> jumbleData = FXCollections.observableArrayList();

        // Read corresponding text files and populate tables
        try (BufferedReader br = Files.newBufferedReader(Paths.get(System.getProperty("user.dir"), "Leaderboards\\wordladder.txt"))) {
            List<String> allLines = br.readAllLines();

            for (String line : allLines) {
                if (line == null) continue;

                String[] parts = line.split(":");
                if (parts.length != 2) continue;
                
                String initials = parts[0];
                if (initials.length() != 3 || initials.matches(".*\\d.*")) continue;

                String score = parts[1];
                if (!score.matches("[0-9]+")) continue;

                wordLadderData.add(new String[]{initials.toUpperCase(), score});
            }

            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (BufferedReader br = Files.newBufferedReader(Paths.get(System.getProperty("user.dir"), "Leaderboards\\jumble.txt"))) {
            List<String> allLines = br.readAllLines();

            for (String line : allLines) {
                if (line == null) continue;

                String[] parts = line.split(":");
                if (parts.length != 2) continue;
                
                String initials = parts[0];
                if (initials.length() != 3 || initials.matches(".*\\d.*")) continue;

                String score = parts[1];
                if (!score.matches("[0-9]+")) continue;

                jumbleData.add(new String[]{initials.toUpperCase(), score});
            }

            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        wordLadderTable.setItems(wordLadderData);
        jumbleTable.setItems(jumbleData);

        wordLadderTable.getSortOrder().add(wordLadderScores);
        wordLadderTable.sort();

        jumbleTable.getSortOrder().add(jumbleScores);
        jumbleTable.sort();
    }

    /** 
     * Initializes game of Word Ladder.
     * 
     * @param event JavaFX event
     * @throws IOException handles errors
     */
    @FXML
    void startWordLadder(ActionEvent event) throws IOException {
        // Set up Word Ladder UI
        FXMLLoader wordLadderUI = new FXMLLoader(App.class.getResource("wordLadder.fxml"));
        double x = ((Node)event.getSource()).getScene().getWidth(), y = ((Node)event.getSource()).getScene().getHeight();
        
        Scene scene = new Scene(wordLadderUI.load(), x, y);

        // Set up scene camera
        PerspectiveCamera camera = new PerspectiveCamera();
        camera.setFieldOfView(45);

        scene.setCamera(camera);

        // Configure game
        WordLadderController ladderController = wordLadderUI.getController();
        ladderController.initialize();
        ladderController.setDifficulty(DIFFICULTY);
        ladderController.initializeWordLadder();

        // Check when a letter or backspace is pressed
        scene.setOnKeyPressed(keyEvent -> {
            if (!(keyEvent.getCode().isLetterKey() || keyEvent.getCode().toString().equals("BACK_SPACE"))) return;

            ladderController.insertLetter(keyEvent.getCode().toString());
        });

        // Customize window before displaying
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Boolean fullscreen = stage.isFullScreen();
        stage.setTitle("Word Games: Word Ladder");
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(fullscreen);
        stage.show();
    }

    /** 
     * Initializes game of Jumble.
     * 
     * @param event JavaFX event
     * @throws IOException handles errors
     */
    @FXML
    void startJumble(ActionEvent event) throws IOException {
        // Set up Jumble UI
        FXMLLoader jumbleUI = new FXMLLoader(App.class.getResource("jumble.fxml"));
        double x = ((Node)event.getSource()).getScene().getWidth(), y = ((Node)event.getSource()).getScene().getHeight();

        Scene scene = new Scene(jumbleUI.load(), x, y);

        // Set up scene camera
        PerspectiveCamera camera = new PerspectiveCamera();
        camera.setFieldOfView(45);

        scene.setCamera(camera);

        // Configure game
        JumbleController jumbleController = jumbleUI.getController();
        jumbleController.initialize();
        jumbleController.setDifficulty(DIFFICULTY);
        jumbleController.initializeJumble();

        // Check when a letter, arrow key, or backspace is pressed
        scene.setOnKeyPressed(keyEvent -> {
            if (!(keyEvent.getCode().isLetterKey() || keyEvent.getCode().toString().equals("BACK_SPACE") || keyEvent.getCode().isArrowKey())) return;
            
            jumbleController.insertLetter(keyEvent.getCode().toString());
        });

        // Customize window before displaying
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Boolean fullscreen = stage.isFullScreen();
        stage.setTitle("Word Games: Jumble");
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(fullscreen);
        stage.show();
    }
}