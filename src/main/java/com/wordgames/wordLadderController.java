package com.wordgames;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import javafx.util.Duration;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Pane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.layout.BorderPane;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;

/** 
 * Main controller for Word Ladder UI.
 */
public class WordLadderController {
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    Media correctSFX = new Media(new File(System.getProperty("user.dir") + "\\src\\main\\resources\\com\\wordgames\\music\\winSFX.wav").toURI().toString());
    Media finishSFX = new Media(new File(System.getProperty("user.dir") + "\\src\\main\\resources\\com\\wordgames\\music\\Finish.wav").toURI().toString());

    @FXML
    private Pane background;

    @FXML
    private GridPane easyGrid, mediumGrid, hardGrid, currentGrid;

    @FXML
    private DialogPane winDialog;

    @FXML
    private Button helpButton, viewResults, enterInitials, muteButton;

    @FXML
    private ScrollPane help;

    @FXML
    private StackPane gamePane;

    @FXML
    private Label timer, paneTitle, paneContent, score;

    @FXML
    private BorderPane initialsPane;

    @FXML
    private TextField initialsField;

    /** 
     * Returns to main menu.
     * 
     * @param event JavaFX event
     * @throws IOException handles errors
     */
    @FXML
    void exitToMenu(ActionEvent event) throws IOException {
        if (initializing) return;
        timeline.stop();
        timeline = null;
        FXMLLoader mainUI = new FXMLLoader(App.class.getResource("UI.fxml"));
        double x = ((Node)event.getSource()).getScene().getWidth(), y = ((Node)event.getSource()).getScene().getHeight();

        Scene scene = new Scene(mainUI.load(), x, y);

        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Boolean fullscreen = stage.isFullScreen();
        stage.setTitle("Word Games");
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(fullscreen);
        stage.show();
    }

    /** 
     * Opens help menu.
     */
    @FXML
    void openHelp() {
        help.setVisible(!help.isVisible());
    }

    /** 
     * Confirms entered initials.
     */
    @FXML
    void enterInitials() {
        List<String> currentData = new ArrayList<>();

        Path filePath = Paths.get(System.getProperty("user.dir"), "Leaderboards\\wordladder.txt");

        try {
            List<String> allLines = Files.readAllLines(filePath);

            for (String line : allLines) {
                if (line == null) continue;

                String[] parts = line.split(":");

                if (parts.length != 2) continue;
                if (parts[0].length() != 3 || parts[0].matches(".*\\d.*")) continue;
                if (!parts[1].matches("[0-9]+")) continue;

                currentData.add(line);
            }

            currentData.add(initialsField.getText() + ":" + (puzzlesSolved * (10 + DIFFICULTY * 5)));

            try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
                for (String word : currentData) {
                    writer.write(word);
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        ((Button)winDialog.lookupButton(ButtonType.PREVIOUS)).setDisable(true);
        initialsPane.setVisible(false);
        winDialog.setVisible(true);
    }

    /**
     * Mutes or unmutes the music.
    */
    @FXML
    void muteMusic() {
        muteButton.setText((Theme.muted ? "Mute" : "Unmute") + " Music");
        Theme.toggleMute();
    }

    private GaussianBlur blur = new GaussianBlur(10);
    private int selected, columnCount, rowCount, timeLeft, puzzlesSolved, currentScore, DIFFICULTY;
    private Boolean won = false, initializing = false;
    private Rotate rotateX, rotateY;
    private Timeline timeline, rotationAnimation;
    private String[] wordList = null;

    /** 
     * Shows results of finished game.
     */
    @FXML
    void showResults() {
        viewResults.setVisible(false);
        winDialog.setVisible(true);
        gamePane.setEffect(blur);
        background.setEffect(blur);
    }

    /** 
     * Schedules dialog box to show after two seconds.
     * 
     * @param title title of dialog box
     * @param content content of dialog box
     */
    void scheduleDialog(String title, String content) {
        paneTitle.setText(title);
        paneContent.setText(content);

        scheduler.schedule(() -> {
            winDialog.setVisible(true);
            gamePane.setEffect(blur);
            background.setEffect(blur);
            helpButton.setVisible(false);
            help.setVisible(false);
        }, 2, TimeUnit.SECONDS);
    }

    void initialize() {
        Theme.setTheme(Theme.currentTheme, background);
        muteButton.setText((Theme.muted ? "Unmute" : "Mute") + " music");
        Button nextButton = (Button)winDialog.lookupButton(ButtonType.NEXT),
        cancelButton = (Button)winDialog.lookupButton(ButtonType.FINISH),
        initialsButton = (Button)winDialog.lookupButton(ButtonType.PREVIOUS);
        
        nextButton.setText("Retry");
        nextButton.setOnAction(event -> {
            initializeWordLadder();
            initialsButton.setDisable(false);
        });
        cancelButton.setText("View Game");
        cancelButton.setOnAction(event -> {
            winDialog.setVisible(false);
            viewResults.setVisible(true);
            gamePane.setEffect(null);
            background.setEffect(null);
        });
        initialsButton.setText("Save Score");
        initialsButton.setOnAction(event -> {
            winDialog.setVisible(false);
            initialsPane.setVisible(true);
        });

        initialsField.setTextFormatter(new TextFormatter<String>(change -> {
            if (change.getControlNewText().toUpperCase().matches("[A-Z]{0,3}")) {
                change.setText(change.getText().toUpperCase());

                return change;
            }

            return null;
        }));

        initialsField.textProperty().addListener((observable, oldValue, newValue) -> {
            enterInitials.setDisable(!newValue.matches("[A-Z]{3}"));
        });
    }

    /** 
     * Tilts jumble game at a given angle.
     * 
     * @param xAngle angle to tilt on x axis
     * @param yAngle angle to tilt on y axis
     */
    private void animate(double xAngle, double yAngle) {
        // Stop any previous animation
        if (rotationAnimation != null)
            rotationAnimation.stop();

        rotationAnimation = new Timeline(
            new KeyFrame(
                Duration.millis(150),
                new KeyValue(rotateX.angleProperty(), xAngle, Interpolator.EASE_BOTH),
                new KeyValue(rotateY.angleProperty(), yAngle, Interpolator.EASE_BOTH)
            )
        );

        rotationAnimation.play();
    }

    /** 
     * Formats seconds to mm:ss.
     * 
     * @param seconds time in seconds to format
     * @return formatted time
     */
    private String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    private void startTimer() {
        if (timeline != null && timeLeft > 0) return;
        score.setText("Score: 0");
        puzzlesSolved = 0;
        currentScore = 0;
        timeLeft = (DIFFICULTY + 1) * 60;
        timer.setText("Time remaining: " + formatTime(timeLeft));

        timeline = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> {
                timeLeft--;

                timer.setText("Time remaining: " + formatTime(timeLeft));

                if (timeLeft <= 0) {
                    timeline.stop();

                    for (Node box : currentGrid.getChildren())
                        box.getStyleClass().add("failed");

                    animate(0, 0);
                    new MediaPlayer(finishSFX).play();
                    scheduleDialog("Time's Up!", "You solved " + puzzlesSolved + " " + (puzzlesSolved == 1 ? "ladder." : "ladders.") + "\nYou scored " + (puzzlesSolved * (10 + DIFFICULTY * 5)) + " points.");
                }
            })
        );

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /** 
     * Sets difficulty of jumble game.
     * 
     * @param difficulty easy: 0, medium: 1, hard: 2
     */
    public void setDifficulty(int difficulty) {
        DIFFICULTY = difficulty;

        easyGrid.setVisible(difficulty == 0);
        mediumGrid.setVisible(difficulty == 1);
        hardGrid.setVisible(difficulty == 2);

        currentGrid = difficulty == 0 ? easyGrid : (difficulty == 1 ? mediumGrid : hardGrid);
        rotateX = new Rotate(0, currentGrid.getWidth() / 2, currentGrid.getHeight() / 2, 0, Rotate.Y_AXIS);
        rotateY = new Rotate(0, currentGrid.getWidth() / 2, currentGrid.getHeight() / 2, 0, Rotate.X_AXIS);

        currentGrid.layoutBoundsProperty().addListener((obs, oldBounds, bounds) -> {
            double centerX = bounds.getMinX() + bounds.getWidth() / 2;
            double centerY = bounds.getMinY() + bounds.getHeight() / 2;

            rotateX.setPivotX(centerX);
            rotateX.setPivotY(centerY);

            rotateY.setPivotX(centerX);
            rotateY.setPivotY(centerY);
        });

        currentGrid.getTransforms().addAll(rotateX, rotateY);
    }

    /** 
     * Changes selected grid square.
     * 
     * @param index index of grid square
     */
    private void setSelected(int index) {
        selected = index;

        double maxTilt = 5;

        double columnPercent = (columnCount - 2.0 * (selected % columnCount + 1)) / (columnCount - 1);
        double rowPercent = (2.0 * (selected / columnCount + 1) - rowCount - 1) / (rowCount - 1);

        double targetX = maxTilt * columnPercent;
        double targetY = maxTilt * rowPercent;

        animate(targetX, targetY);
    }

    /** 
     * Finds grid square at specified index.
     * 
     * @param index index of grid square
     * @return grid square at index
     */
    private Label getBox(int index) {
        return (Label) currentGrid.getChildren().get(index);
    }

    /** 
     * Finds ladder created by all typed letters.
     * 
     * @return ordered list of words in ladder
     */
    private String[] getFullLadder() {
        List<String> ladder = new ArrayList<>();

        for (int i = 0; i < rowCount ; i++) {
            String word = "";

            for(int j = 0; j < columnCount; j++)
                word = word + getBox(j + i * columnCount).getText().toLowerCase();

            ladder.add(word);
        }

        return ladder.toArray(new String[0]);
    }

    /** 
     * Clears game of Word Ladder and starts a new round.
     */
    public void initializeWordLadder() {
        initializing = true;
        winDialog.setVisible(false);
        helpButton.setVisible(true);
        gamePane.setEffect(null);
        background.setEffect(null);

        String[] ladders = WordLadder.generateLadder(DIFFICULTY);
        wordList = WordLadder.getWordList(DIFFICULTY);

        columnCount = currentGrid.getColumnCount();
        rowCount = currentGrid.getRowCount();

        for (Node box : currentGrid.getChildren()) {
            ((Label)box).setText("");
            ((Label)box).getStyleClass().remove("correct");
            ((Label)box).getStyleClass().remove("selected");
            ((Label)box).getStyleClass().remove("failed");
            ((Label)box).getStyleClass().remove("invalid");
            ((Label)box).getStyleClass().remove("not-one-off");
        }

        String selectedLadder = ladders[new Random().nextInt(ladders.length)];
        String[] parts = selectedLadder.split(":");

        //System.out.println(selectedLadder);

        setSelected(DIFFICULTY + 3);
        getBox(selected).getStyleClass().add("selected");

        for (int i = 0; i < DIFFICULTY + 3; i++) {
            Label topBox = getBox(i);
            topBox.setText(Character.toString(parts[0].charAt(i)).toUpperCase());

            Label bottomBox = getBox(i + (int)Math.pow(DIFFICULTY + 3, 2));
            bottomBox.setText(Character.toString(parts[3 + DIFFICULTY].charAt(i)).toUpperCase());
        }

        startTimer();

        initializing = false;
        won = false;
    }
    
    /** 
     * Handles key presses.
     * 
     * @param key the key pressed
     */
    public void insertLetter(String key) {
        if (initializing || won || timeLeft <= 0) return;

        Boolean endOfWord = (selected + 1) % columnCount == 0;
        Boolean endOfLadder = endOfWord && selected == (columnCount * rowCount - columnCount - 1);

        if (!key.equals("BACK_SPACE")) {
            Label selectedBox = getBox(selected);

            if (endOfLadder && selectedBox.getText() != "") return;

            if (getBox(selected - 1).getStyleClass().contains("invalid")
             || getBox(selected - 1).getStyleClass().contains("not-one-off")) return; // previous word was invalid or wasn't off by one letter

            if (endOfWord) { // typed full word
                Set<String> set = new HashSet<>(Arrays.asList(wordList));
                String fullWord = "";

                for (int i = columnCount - 1; i > 0; i--)
                    fullWord += getBox(selected - i).getText().toLowerCase();
                
                fullWord += key.toLowerCase();

                if (set.contains(fullWord)) {
                    Set<String> pairSet = new HashSet<>(Arrays.asList(WordLadder.getPairs(DIFFICULTY)));
                    String prevWord = "";
                    String nextWord = "";

                    for (int i = 1; i <= columnCount; i++) {
                        prevWord += getBox(selected - (columnCount * 2 - i)).getText().toLowerCase();
                        nextWord += getBox(selected + i).getText().toLowerCase();
                    }
                    
                    if (Arrays.asList(getFullLadder()).contains(fullWord))
                        for (int i = selected; i > selected - columnCount; i--)
                            getBox(i).getStyleClass().add("invalid");
                    else if (!pairSet.contains(prevWord + ":" + fullWord) || (!nextWord.equals("") && !pairSet.contains(fullWord + ":" + nextWord)))
                        for (int i = selected; i > selected - columnCount; i--)
                            getBox(i).getStyleClass().add("not-one-off");
                } else
                    for (int i = selected; i > selected - columnCount; i--)
                        getBox(i).getStyleClass().add("invalid");
            }

            if (endOfLadder) {
                selectedBox.setText(key);

                Set<String> pairSet = new HashSet<>(Arrays.asList(WordLadder.getPairs(DIFFICULTY)));
                String[] ladder = getFullLadder();

                for (int i = 0; i < ladder.length - 1; i++)
                    if (!pairSet.contains(ladder[i] + ":" + ladder[i + 1])) return;

                won = true;
                timeline.stop();
                puzzlesSolved += 1;
                currentScore += 10 + DIFFICULTY * 5;
                score.setText("Score: " + Integer.toString(currentScore));

                for (Node box : currentGrid.getChildren())
                    box.getStyleClass().add("correct");

                // Play the sound
                new MediaPlayer(correctSFX).play();

                animate(0, 0);

                scheduler.schedule(() -> Platform.runLater(() -> {
                    initializeWordLadder();
                    timeline.play();
                }), 2, TimeUnit.SECONDS);

                return;
            }

            selectedBox.setText(key);
            selectedBox.getStyleClass().remove("selected");
            getBox(selected + 1).getStyleClass().add("selected");

            setSelected(selected += 1);
        } else {
            if (selected == columnCount) return;

            if (selected % columnCount == 0)
                for (int i = selected; i > selected - columnCount; i--) {
                    getBox(i - 1).getStyleClass().remove("invalid");
                    getBox(i - 1).getStyleClass().remove("not-one-off");
                }

            Label selectedBox = getBox(selected);

            if (endOfLadder && selectedBox.getText() != "") {
                selectedBox.setText("");

                for (int i = selected; i > selected - columnCount; i--) {
                    getBox(i).getStyleClass().remove("invalid");
                    getBox(i).getStyleClass().remove("not-one-off");
                }

                return;
            }

            Label prevBox = getBox(selected - 1);

            prevBox.setText("");
            selectedBox.getStyleClass().remove("selected");
            prevBox.getStyleClass().add("selected");

            setSelected(selected -= 1);
        }
    }
}