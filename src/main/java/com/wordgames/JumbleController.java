package com.wordgames;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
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
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.scene.layout.Pane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/** 
 * Main controller for Jumble UI.
 */
public class JumbleController {
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    // Load sound effects
    Media correctSFX = new Media(getClass().getResource("/com/wordgames/music/winSFX.wav").toExternalForm());
    Media finishSFX = new Media(getClass().getResource("/com/wordgames/music/Finish.wav").toExternalForm());

    @FXML
    private Pane background;

    @FXML
    private VBox easyJumble, mediumJumble, hardJumble, currentJumble;

    @FXML
    private Label clueLabel, score, timer, paneTitle, paneContent;

    @FXML
    private GridPane easyClue, mediumClue, hardClue, currentClue;

    @FXML
    private DialogPane winDialog;

    @FXML
    private ScrollPane help;

    @FXML
    private StackPane gamePane;

    @FXML
    private BorderPane cluePane, initialsPane;

    @FXML
    private TextField initialsField;

    @FXML
    private Button helpButton, viewResults, enterInitials, muteButton;

    /** 
     * Returns to main menu.
     * 
     * @param event JavaFX event
     * @throws IOException handles errors
     */
    @FXML
    void exitToMenu(ActionEvent event) throws IOException {
        if (initializing) return; // Don't exit if game still loading
        timeline.stop();
        timeline = null;

        // Load main menu 
        FXMLLoader mainUI = new FXMLLoader(App.class.getResource("UI.fxml"));
        double x = ((Node)event.getSource()).getScene().getWidth(), y = ((Node)event.getSource()).getScene().getHeight();

        Scene scene = new Scene(mainUI.load(), x, y);

        // Customize window before displaying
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

        Path filePath = Paths.get(System.getProperty("user.dir"), "Leaderboards\\jumble.txt");

        // Load valid names and scores from Jumble leaderboard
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

            currentData.add(initialsField.getText() + ":" + (puzzlesSolved * (20 + DIFFICULTY * 10)));

            try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
                for (String word : currentData) {
                    writer.write(word);
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        // Prevent save button from being pressed again and close save dialog
        ((Button)winDialog.lookupButton(ButtonType.PREVIOUS)).setDisable(true);
        initialsPane.setVisible(false);
        winDialog.setVisible(true);
    }

    /**
     * Closes initials dialog.
     */
    @FXML
    void cancelInitials() {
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

    /** 
     * Schedules dialog box to show after two seconds.
     * 
     * @param title title of dialog box
     * @param content content of dialog box
     */
    void scheduleDialog(String title, String content) {
        // Customize DialogPane
        paneTitle.setText(title);
        paneContent.setText(content);

        // Show DialogPane after 2 seconds
        scheduler.schedule(() -> {
            winDialog.setVisible(true);
            gamePane.setEffect(blur);
            cluePane.setEffect(blur);
            background.setEffect(blur);
            helpButton.setVisible(false);
            help.setVisible(false);
        }, 2, TimeUnit.SECONDS);
    }

    /** 
     * Blurs the background and shows results of finished game.
     */
    @FXML
    void showResults() {
        viewResults.setVisible(false);
        winDialog.setVisible(true);
        gamePane.setEffect(blur);
        cluePane.setEffect(blur);
        background.setEffect(blur);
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

    private GaussianBlur blur = new GaussianBlur(10);
    private Boolean initializing = false, won = false;
    private int selected, DIFFICULTY, WORD_LENGTH, columnCount, rowCount, timeLeft, puzzlesSolved, currentScore;
    private String[] wordList = null;
    private String correctAnswer;
    private Rotate rotateX, rotateY;
    private Timeline timeline, rotationAnimation;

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
        if (timeline != null && timeLeft > 0) return; // Don't start multiple timers
        score.setText("Score: 0");
        puzzlesSolved = 0;
        currentScore = 0;
        timeLeft = (DIFFICULTY + 1) * 90;
        timer.setText("Time remaining: " + formatTime(timeLeft));

        timeline = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> {
                timeLeft--;

                timer.setText("Time remaining: " + formatTime(timeLeft));

                if (timeLeft <= 0) { // When timer runs out
                    timeline.stop();

                    // Make grid borders red
                    for (int i = 0; i < WORD_LENGTH * (WORD_LENGTH + 1); i++)
                        getBox(i).getStyleClass().add("failed");

                    animate(0, 0);
                    new MediaPlayer(finishSFX).play(); // Play finish sound effect
                    scheduleDialog("Time's Up!", "You solved " + puzzlesSolved + " " + (puzzlesSolved == 1 ? "jumble." : "jumbles.") + "\nYou scored " + (puzzlesSolved * (20 + DIFFICULTY * 10)) + " points.");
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
        WORD_LENGTH = difficulty + 3; // Easy: 3 letters, Medium: 4, Hard: 5

        // Show correct Jumble and clue for difficulty
        easyJumble.setVisible(difficulty == 0);
        easyClue.setVisible(difficulty == 0);
        mediumJumble.setVisible(difficulty == 1);
        mediumClue.setVisible(difficulty == 1);
        hardJumble.setVisible(difficulty == 2);
        hardClue.setVisible(difficulty == 2);

        currentJumble = difficulty == 0 ? easyJumble : (difficulty == 1 ? mediumJumble : hardJumble);
        currentClue = difficulty == 0 ? easyClue : (difficulty == 1 ? mediumClue : hardClue);

        rotateX = new Rotate(0, currentJumble.getWidth() / 2, currentJumble.getHeight() / 2, 0, Rotate.Y_AXIS);
        rotateY = new Rotate(0, currentJumble.getWidth() / 2, currentJumble.getHeight() / 2, 0, Rotate.X_AXIS);

        // Make sure tilt looks correct when window size changes
        currentJumble.layoutBoundsProperty().addListener((obs, oldBounds, bounds) -> {
            double centerX = bounds.getMinX() + bounds.getWidth() / 2;
            double centerY = bounds.getMinY() + bounds.getHeight() / 2;

            rotateX.setPivotX(centerX);
            rotateX.setPivotY(centerY);

            rotateY.setPivotX(centerX);
            rotateY.setPivotY(centerY);
        });

        currentJumble.getTransforms().addAll(rotateX, rotateY);
    }
    
    /** 
     * Changes selected grid square.
     * 
     * @param index index of grid square
     */
    private void setSelected(int index) {
        selected = index;

        if (won && !initializing) return; // Don't tilt if game is in won state

        // Only tilt if main jumble grid is selected
        if (index / WORD_LENGTH <= WORD_LENGTH - 1) {
            double maxTilt = 5;

            double columnPercent = (columnCount - 2.0 * (selected % columnCount + 1)) / (columnCount - 1);
            double rowPercent = (2.0 * (selected / columnCount + 1) - rowCount - 1) / (rowCount - 1);

            double targetX = maxTilt * columnPercent;
            double targetY = maxTilt * rowPercent;

            animate(targetX, targetY);
        } else
            animate(0, 0);
        
    }

    // Runs when Jumble is started
    void initialize() {
        Theme.setTheme(Theme.currentTheme, background, false);
        muteButton.setText((Theme.muted ? "Unmute" : "Mute") + " Music");
        Button nextButton = (Button)winDialog.lookupButton(ButtonType.NEXT),
        cancelButton = (Button)winDialog.lookupButton(ButtonType.FINISH),
        initialsButton = (Button)winDialog.lookupButton(ButtonType.PREVIOUS);
        
        // Initialize dialog buttons
        nextButton.setText("Retry");
        nextButton.setOnAction(event -> {
            initializeJumble();
            initialsButton.setDisable(false);
        });
        cancelButton.setText("View Game");
        cancelButton.setOnAction(event -> {
            winDialog.setVisible(false);
            viewResults.setVisible(true);
            gamePane.setEffect(null);
            cluePane.setEffect(null);
            background.setEffect(null);
        });
        initialsButton.setText("Save Score");
        initialsButton.setOnAction(event -> {
            winDialog.setVisible(false);
            initialsPane.setVisible(true);
        });

        // Only allow a max of 3 capital letters to be input into initials field
        initialsField.setTextFormatter(new TextFormatter<String>(change -> {
            if (change.getControlNewText().toUpperCase().matches("[A-Z]{0,3}")) {
                change.setText(change.getText().toUpperCase());

                return change;
            }

            return null;
        }));

        // Disable initials enter button if input is invalid
        initialsField.textProperty().addListener((observable, oldValue, newValue) -> {
            enterInitials.setDisable(!newValue.matches("[A-Z]{3}"));
        });
    }

    /** 
     * Finds grid square at specified index.
     * 
     * @param index index of grid square
     * @return grid square at index
     */
    private Label getBox(int index) {
        if (index / WORD_LENGTH <= WORD_LENGTH - 1) { // If a square in the main grid is selected
            GridPane grid = (GridPane)(Node)currentJumble.getChildren().get((index / WORD_LENGTH) * 2 + 1);
            
            return (Label)(Node)grid.getChildren().get((index % WORD_LENGTH) * 2);
        } else // If a square in the clue grid is selcted
            return (Label)(Node)currentClue.getChildren().get((index % WORD_LENGTH) * 2);
    }

    /** 
     * Finds all circled letters.
     * 
     * @return word formed from circled letters
     */
    private String getCircled() {
        String circledLetters = "";

        // Loop through grid and combine all encircled letters to form a scrambled word 
        for (int i = 0; i < WORD_LENGTH * WORD_LENGTH; i++) {
            GridPane grid = (GridPane)(Node)currentJumble.getChildren().get((i / WORD_LENGTH) * 2 + 1);
            Circle circle = (Circle)(Node)grid.getChildren().get((i % WORD_LENGTH) * 2 + 1);

            if (!circle.isVisible()) continue;
            
            circledLetters += getBox(i).getText();
        }

        return circledLetters.toLowerCase();
    }

    /** 
     * Checks if entire jumble is filled.
     * 
     * @return whether entire jumble is filled or not
     */
    private Boolean allFilled() {
        Boolean filled = true;

        // Loop through all squares and break if empty
        for (int i = 0; i < WORD_LENGTH * WORD_LENGTH; i++)
            if (getBox(i).getText().equals("")) {
                filled = false;
                break;
            }

        return filled;
    }

    private void checkClue() {
        String scrambledWord = getCircled();
        Set<String> set = new HashSet<>(Arrays.asList(wordList));
        String fullWord = "";
        Boolean invalid = false;

        // Break if any invalid words are present
        for (int i = 0; i < WORD_LENGTH * WORD_LENGTH; i++) {
            if (!getBox(i).getStyleClass().contains("invalid")) continue;

            invalid = true; break;
        }

        // Get entered word in final grid
        for (int i = 0; i < (currentClue.getChildren().size() / 2); i++) {
            Label box = (Label)(Node)currentClue.getChildren().get(i * 2);
            fullWord += box.getText().toLowerCase();
        }

        // If any words are invalid, mark final grid invalid and return
        if ((!(set.contains(fullWord) && Jumble.areAnagrams(scrambledWord, fullWord)) || invalid) && allFilled() && fullWord.length() == WORD_LENGTH) {
            for (int i = 0; i < (currentClue.getChildren().size() / 2); i++) {
                Label box = (Label)(Node)currentClue.getChildren().get(i * 2);
                if(!box.getStyleClass().contains("invalid")) box.getStyleClass().add("invalid");
            }

            return;
        }

        // If nothing is invalid, set letters in final grid to normal color
        for (int i = 0; i < (currentClue.getChildren().size() / 2); i++) {
            Label box = (Label)(Node)currentClue.getChildren().get(i * 2);
            box.getStyleClass().remove("invalid");
        }
    }

    private void checkGame() {
        // If any word if invalid, return
        for (int i = 0; i < WORD_LENGTH * (WORD_LENGTH + 1); i++)
            if (getBox(i).getStyleClass().contains("invalid")) return;
        
        String typedClue = "";

        // Combined typed letters in final grid to form a word
        for (int i = 0; i < (currentClue.getChildren().size() / 2); i++) {
            Label box = (Label)(Node)currentClue.getChildren().get(i * 2);
            typedClue += box.getText().toLowerCase();
        }

        if (!typedClue.equals(correctAnswer)) return;

        // Award points
        won = true;
        timeline.stop();
        puzzlesSolved += 1;
        currentScore += 20 + DIFFICULTY * 10;
        score.setText("Score: " + Integer.toString(currentScore));

        // Set all square borders to green
        for (int i = 0; i < WORD_LENGTH * (WORD_LENGTH + 1); i++)
            getBox(i).getStyleClass().add("correct");
        
        // Play the sound
        new MediaPlayer(correctSFX).play();

        // Reset tilt
        animate(0, 0);

        // Start next round after two seconds
        scheduler.schedule(() -> Platform.runLater(() -> {
            initializeJumble();
            timeline.play();
        }), 2, TimeUnit.SECONDS);
    }

    /** 
     * Clears game of Jumble and starts a new round.
     */
    public void initializeJumble() {
        // Remove all blurs and start initializing 
        initializing = true;
        winDialog.setVisible(false);
        helpButton.setVisible(true);
        gamePane.setEffect(null);
        cluePane.setEffect(null);
        background.setEffect(null);

        columnCount = WORD_LENGTH;
        rowCount = WORD_LENGTH;

        setSelected(0);
        wordList = WordLadder.getWordList(DIFFICULTY);

        // Clear all text and border effects, and remove all circles
        for (int i = 0; i < WORD_LENGTH * (WORD_LENGTH + 1); i++) {
            getBox(i).getStyleClass().remove("selected");
            getBox(i).getStyleClass().remove("correct");
            getBox(i).getStyleClass().remove("failed");
            getBox(i).getStyleClass().remove("invalid");
            getBox(i).setText("");
            
            if (i / WORD_LENGTH > WORD_LENGTH - 1) continue;

            GridPane grid = (GridPane)(Node)currentJumble.getChildren().get((i / WORD_LENGTH) * 2 + 1);
            Circle circle = (Circle)(Node)grid.getChildren().get((i % WORD_LENGTH) * 2 + 1);
            circle.setVisible(false);
        }

        getBox(selected).getStyleClass().add("selected");

        String[] jumbles = Jumble.generateJumble(DIFFICULTY);
        
        Random rand = new Random();

        String selectedJumble = jumbles[rand.nextInt(jumbles.length)];
        String[] parts = selectedJumble.split(":");
        String clue = parts[0];
        correctAnswer = parts[1];
        String answer;

        do
            answer = Jumble.scramble(parts[1]);
        while (answer.equals(parts[1]));

        clueLabel.setText(clue);

        String[] letters = new String[answer.length()];
        List<String> selectedWords = new ArrayList<>();
        int[] lettersContained = new int[answer.length()];

        // Put a scrambled word on each row of the main grid and circle the letter that is part of the final word
        for (int i = 0; i < answer.length(); i++) {
            letters[i] = Character.toString(answer.charAt(i));
            String randomWord;
            
            do
                randomWord = Jumble.randomWord(DIFFICULTY);
            while (randomWord.equals(correctAnswer) || !randomWord.contains(letters[i]) || selectedWords.contains(randomWord));

            selectedWords.add(randomWord);
            lettersContained[i] = randomWord.indexOf(letters[i]);

            Label label = (Label)(Node)currentJumble.getChildren().get(i * 2);
            GridPane grid = (GridPane)(Node)currentJumble.getChildren().get(i * 2 + 1);
            String scambledWord;

            do
                scambledWord = Jumble.scramble(randomWord);
            while (scambledWord.equals(randomWord));

            label.setText(scambledWord.toUpperCase());
            
            Circle circle = (Circle)(Node)grid.getChildren().get(lettersContained[i] * 2 + 1);
            circle.setVisible(true);
        }

        startTimer();

        initializing = false;
        won = false;
        //System.out.println(parts[1]);
    }

    /** 
     * Handles key presses.
     * 
     * @param key the key pressed
     */
    public void insertLetter(String key) {
        if (initializing || won || timeLeft <= 0) return; // Don't run if game is starting, game is won, or time is up

        if (key.equals("BACK_SPACE")) { // Backspace pressed
            GridPane grid = (GridPane)(Parent)getBox(selected).getParent();

            // Clear word text effects
            for (int i = 0; i < (grid.getChildren().size() / 2); i++) {
                Label box = (Label)(Node)grid.getChildren().get(i * 2);
                box.getStyleClass().remove("invalid");
            }

            // Move selection correctly
            if (getBox(selected).getText().equals("") && selected != 0) {
                getBox(selected).getStyleClass().remove("selected");
                    
                setSelected(selected - 1);
                getBox(selected).getStyleClass().add("selected");
                getBox(selected).setText("");

                grid = (GridPane)(Parent)getBox(selected).getParent();

                for (int i = 0; i < (grid.getChildren().size() / 2); i++) {
                    Label box = (Label)(Node)grid.getChildren().get(i * 2);
                    box.getStyleClass().remove("invalid");
                }

                return;
            }
            
            getBox(selected).setText("");
            checkClue();
        } else if (key.length() == 1) { // Letter key pressed
            getBox(selected).setText(key.toUpperCase());

            GridPane grid = (GridPane)(Parent)getBox(selected).getParent();
            String scrambledWord;

            if (selected / WORD_LENGTH <= WORD_LENGTH - 1) // If main grid is selected
                scrambledWord = ((Label)(Node)currentJumble.getChildren().get((selected / WORD_LENGTH) * 2)).getText().toLowerCase();
            else // If clue grid is selected
                scrambledWord = getCircled();

            String fullWord = "";

            // Form full word typed in row
            for (int i = 0; i < (grid.getChildren().size() / 2); i++) {
                Label box = (Label)(Node)grid.getChildren().get(i * 2);
                fullWord += box.getText().toLowerCase();
            }

            Set<String> set = new HashSet<>(Arrays.asList(wordList));

            // Change text color
            if (grid != currentClue || (grid == currentClue && allFilled())) {
                for (int i = 0; i < (grid.getChildren().size() / 2); i++) {
                    Label box = (Label)(Node)grid.getChildren().get(i * 2);

                    if ((Jumble.areAnagrams(scrambledWord, fullWord) && set.contains(fullWord)) || fullWord.length() != WORD_LENGTH)
                        box.getStyleClass().remove("invalid");
                    else
                        if(!box.getStyleClass().contains("invalid")) box.getStyleClass().add("invalid");
                }
            }
                
            checkClue();

            if (allFilled()) checkGame();

            if (selected == WORD_LENGTH * (WORD_LENGTH + 1) - 1) return;

            getBox(selected).getStyleClass().remove("selected");
                    
            setSelected(selected + 1);
            getBox(selected).getStyleClass().add("selected");
        } else { // Arrow key pressed
            switch (key) {
                case "UP":
                    if (selected / WORD_LENGTH == 0) return;
                    getBox(selected).getStyleClass().remove("selected");

                    setSelected(selected - WORD_LENGTH);
                    getBox(selected).getStyleClass().add("selected");

                    break;
                case "DOWN":
                    if (selected / WORD_LENGTH == WORD_LENGTH) return;
                    getBox(selected).getStyleClass().remove("selected");

                    setSelected(selected + WORD_LENGTH);
                    getBox(selected).getStyleClass().add("selected");

                    break;
                case "LEFT":
                    if (selected == 0) return;
                    getBox(selected).getStyleClass().remove("selected");
                    
                    setSelected(selected - 1);
                    getBox(selected).getStyleClass().add("selected");

                    break;
                case "RIGHT":
                    if (selected == WORD_LENGTH * (WORD_LENGTH + 1) - 1) return;
                    getBox(selected).getStyleClass().remove("selected");
                    
                    setSelected(selected + 1);
                    getBox(selected).getStyleClass().add("selected");

                    break;
            }
        }
    }
}