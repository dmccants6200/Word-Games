package com.wordgames;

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
    public static void play(String audioName, boolean forceUnmute) {
        // Stop audio unless already playing and not muted or not forcible unmuted
        if (player != null) {
            if (audioName.equals(currentTheme) && (!muted || !forceUnmute)) return;

            player.stop();
            player.dispose();
        }

        // Find audio file and play
        Media media = new Media(Theme.class.getResource("/com/wordgames/music/" + audioName + ".wav").toExternalForm());        
        player = new MediaPlayer(media);
        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.play();
        player.setMute(false);
        muted = false;
    }
    
    /** 
     * Plays music and changes background based on specified theme.
     * 
     * @param theme specified theme
     * @param background background Pane to change
     */
    public static void setTheme(String theme, @SuppressWarnings("exports") Pane background, boolean forceUnmute) {
        play(theme, forceUnmute);
        currentTheme = theme;

        // Find desired image and set as background
        BackgroundImage backgroundImage = new BackgroundImage(
            new Image(Theme.class.getResource("/com/wordgames/images/" + theme + "/" + theme + "0.png").toExternalForm(), 0, 0, true, true),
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