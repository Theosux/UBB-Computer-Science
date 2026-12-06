package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

/**
 * The message windows of the app: information, error and confirmation
 */
public class MessageAlert {
    // * clasa utilitara, doar metode statice

    private MessageAlert() {
    }

    /**
     * Shows a message and waits until the user closes it
     *
     * @param owner the window above which the message is shown, can be null
     * @param type the type of the message (ex: Alert.AlertType.INFORMATION)
     * @param header the title of the message
     * @param text the message
     */
    public static void showMessage(Stage owner, Alert.AlertType type, String header, String text) {
        Alert message = new Alert(type);
        message.setHeaderText(header);
        message.setContentText(text);
        // * mesajul sta deasupra ferestrei owner
        message.initOwner(owner);
        message.showAndWait();
    }

    /**
     * Shows an error message and waits until the user closes it
     *
     * @param owner the window above which the message is shown, can be null
     * @param text the description of the error
     */
    public static void showErrorMessage(Stage owner, String text) {
        Alert message = new Alert(Alert.AlertType.ERROR);
        message.initOwner(owner);
        message.setTitle("Mesaj eroare");
        message.setContentText(text);
        message.showAndWait();
    }

    /**
     * Asks the user to confirm an action
     *
     * @param owner the window above which the question is shown, can be null
     * @param header the title of the question
     * @param text the question
     * @return true if the user pressed Yes, false otherwise
     */
    public static boolean showConfirmation(Stage owner, String header, String text) {
        Alert message = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        message.setHeaderText(header);
        message.initOwner(owner);
        // * inchis din X = No
        return message.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
