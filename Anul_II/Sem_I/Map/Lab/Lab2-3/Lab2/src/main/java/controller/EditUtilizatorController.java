package controller;

import domain.Utilizator;
import domain.validators.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.ReteaService;
import service.ServiceException;

/**
 * The controller of the edit window, used both for adding (the user is null) and for updating a user
 * The id is never typed: it is generated at add and kept at update
 */
public class EditUtilizatorController {

    // * aceleasi nume ca fx:id-urile din fxml
    @FXML
    private TextField campPrenume;
    @FXML
    private TextField campNume;

    private ReteaService service;
    private Stage dialogStage;
    // * null = adaugare, altfel utilizatorul de modificat
    private Utilizator utilizator;

    /**
     * Gives the controller what it needs; called after the fxml file was loaded
     *
     * @param service the service used to save the user
     * @param dialogStage the window of this controller
     * @param utilizator the user selected in the table, null when a new user is added
     */
    public void setService(ReteaService service, Stage dialogStage, Utilizator utilizator) {
        this.service = service;
        this.dialogStage = dialogStage;
        this.utilizator = utilizator;
        // * la modificare punem datele vechi in campuri
        if (utilizator != null) {
            campPrenume.setText(utilizator.getFirstName());
            campNume.setText(utilizator.getLastName());
        }
    }

    @FXML
    private void onSalveaza() {
        String prenume = campPrenume.getText().trim();
        String nume = campNume.getText().trim();
        try {
            if (utilizator == null) {
                Utilizator adaugat = service.adaugaUtilizator(prenume, nume);
                // * afisam si id-ul primit din baza de date
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION,
                        "Utilizator adaugat", "Adaugat: " + adaugat);
            } else {
                Utilizator modificat = service.modificaUtilizator(utilizator.getId(), prenume, nume);
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION,
                        "Utilizator modificat", "Modificat: " + modificat);
            }
            // * tabelul se reincarca singur, prin observer
            dialogStage.close();
        } catch (ValidationException | ServiceException e) {
            // * fereastra ramane deschisa ca sa poata corecta
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(dialogStage, "Eroare la stocarea datelor: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, "Date invalide: " + e.getMessage());
        }
    }

    @FXML
    private void onRenunta() {
        dialogStage.close();
    }
}
