/** 
 * Main Word Games module.
 */
module com.wordgames {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    opens com.wordgames to javafx.fxml;
    exports com.wordgames;
}