package com.wordgames;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;

/** 
 * Main controller for background and music themes.
 */
public class Theme {
    /** 
     * Current selected theme.
     */
    public static String currentTheme = "Default";
    private static MediaPlayer player;
    public static boolean muted = false;

    /** 
     * Starts playing specified audio.
     * 
     * @param audioName name of audio
     */
    public static void play(String audioName) {
        if (player != null) {
            if (audioName == "Default" || audioName == Theme.currentTheme) return;
            player.stop();
            player.dispose();
        }

        Media media = new Media(new File(System.getProperty("user.dir") + "\\src\\main\\resources\\com\\wordgames\\music\\" + audioName + ".wav").toURI().toString());
        player = new MediaPlayer(media);
        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.play();
        muted = false;
    }
    
    /** 
     * Plays music and changes background based on specified theme.
     * 
     * @param theme specified theme
     * @param background background Pane to change
     */
    public static void setTheme(String theme, @SuppressWarnings("exports") Pane background) {
        play(theme);
        currentTheme = theme;

        File imageFolder = new File(System.getProperty("user.dir") + "\\src\\main\\resources\\com\\wordgames\\images\\" + theme);
        List<File> imageFiles = new ArrayList<>();

        for (File f : imageFolder.listFiles())
            if (f.isFile() && f.getName().toLowerCase().endsWith(".png") ||
                    f.getName().toLowerCase().endsWith(".jpg") ||
                    f.getName().toLowerCase().endsWith(".jpeg")) {
                imageFiles.add(f);
            }

        BackgroundImage backgroundImage = new BackgroundImage(
            new Image(imageFiles.get(0).toURI().toString(), 0, 0, true, true),
            BackgroundRepeat.NO_REPEAT,
            BackgroundRepeat.NO_REPEAT,
            BackgroundPosition.CENTER,
            new BackgroundSize(100, 100, false, false, false, true));

        background.setBackground(new Background(backgroundImage));
    }

    public static void toggleMute() {
        muted = !muted;
        player.setMute(muted);
    }
}
