package controller;

import domain.StatusCerere;
import domain.Utilizator;
import domain.validators.ValidationException;
import dto.CerereDTO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.CererePrietenieService;
import service.ReteaService;
import service.ServiceException;
import util.paging.Page;
import util.paging.Pageable;
import utils.events.EntityChangeEvent;
import utils.observer.Observer;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * The controller of the main window: the users on pages and, for the user selected in the table
 * (the current user), the friends on pages and the received friend requests
 * It is an Observer of the two services: after every change it reloads the tables
 */
public class UtilizatorController implements Observer<EntityChangeEvent> {

    // * campurile @FXML le completeaza FXMLLoader, numele = fx:id
    @FXML
    private TableView<Utilizator> tabelUtilizatori;
    @FXML
    private TableColumn<Utilizator, Long> coloanaId;
    @FXML
    private TableColumn<Utilizator, String> coloanaPrenume;
    @FXML
    private TableColumn<Utilizator, String> coloanaNume;
    @FXML
    private Button butonAnterioara;
    @FXML
    private Button butonUrmatoarea;
    @FXML
    private Label etichetaPagina;
    @FXML
    private Button butonModifica;
    @FXML
    private Button butonSterge;

    @FXML
    private Label etichetaCurent;
    @FXML
    private VBox panouCurent;
    @FXML
    private TableView<Utilizator> tabelPrieteni;
    @FXML
    private TableColumn<Utilizator, Long> coloanaIdPrieten;
    @FXML
    private TableColumn<Utilizator, String> coloanaPrenumePrieten;
    @FXML
    private TableColumn<Utilizator, String> coloanaNumePrieten;
    @FXML
    private Button butonPrieteniAnterioara;
    @FXML
    private Button butonPrieteniUrmatoarea;
    @FXML
    private Label etichetaPaginaPrieteni;
    @FXML
    private Button butonStergePrietenie;
    @FXML
    private TableView<CerereDTO> tabelCereri;
    @FXML
    private TableColumn<CerereDTO, Long> coloanaIdCerere;
    @FXML
    private TableColumn<CerereDTO, String> coloanaExpeditor;
    @FXML
    private TableColumn<CerereDTO, StatusCerere> coloanaStatus;
    @FXML
    private TableColumn<CerereDTO, LocalDateTime> coloanaData;
    @FXML
    private Button butonAccepta;
    @FXML
    private Button butonRespinge;
    @FXML
    private TextField campDestinatar;

    // * listele afisate de tabele, cand se schimba se redeseneaza tabelul
    private final ObservableList<Utilizator> modelUtilizatori = FXCollections.observableArrayList();
    private final ObservableList<Utilizator> modelPrieteni = FXCollections.observableArrayList();
    private final ObservableList<CerereDTO> modelCereri = FXCollections.observableArrayList();

    // * service-urile vin din StartApplication, prin setService
    private ReteaService service;
    private CererePrietenieService serviceCereri;
    private int marimePagina;
    // * paginile incep de la 0
    private int pagina = 0;
    private int totalPagini = 1;
    private int paginaPrieteni = 0;
    private int totalPaginiPrieteni = 1;

    @FXML
    private void initialize() {
        // * apelata de FXMLLoader, aici service-urile sunt inca null
        // * "firstName" = coloana afiseaza getFirstName()
        coloanaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        coloanaPrenume.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        coloanaNume.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        coloanaIdPrieten.setCellValueFactory(new PropertyValueFactory<>("id"));
        coloanaPrenumePrieten.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        coloanaNumePrieten.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        coloanaIdCerere.setCellValueFactory(new PropertyValueFactory<>("id"));
        coloanaExpeditor.setCellValueFactory(new PropertyValueFactory<>("expeditor"));
        coloanaStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        coloanaData.setCellValueFactory(new PropertyValueFactory<>("data"));

        tabelUtilizatori.setItems(modelUtilizatori);
        tabelPrieteni.setItems(modelPrieteni);
        tabelCereri.setItems(modelCereri);

        // * butoanele sunt inactive cat timp nu e selectat nimic
        var faraUtilizator = tabelUtilizatori.getSelectionModel().selectedItemProperty().isNull();
        butonModifica.disableProperty().bind(faraUtilizator);
        butonSterge.disableProperty().bind(faraUtilizator);
        // * la fel partea din dreapta, fara utilizator curent
        panouCurent.disableProperty().bind(faraUtilizator);
        butonStergePrietenie.disableProperty().bind(tabelPrieteni.getSelectionModel().selectedItemProperty().isNull());
        var faraCerere = tabelCereri.getSelectionModel().selectedItemProperty().isNull();
        butonAccepta.disableProperty().bind(faraCerere);
        butonRespinge.disableProperty().bind(faraCerere);

        // * utilizatorul selectat = utilizatorul curent, ii incarcam prietenii si cererile
        tabelUtilizatori.getSelectionModel().selectedItemProperty().addListener((proprietate, vechi, nou) -> {
            paginaPrieteni = 0;
            incarcaUtilizatorCurent();
        });
    }

    /**
     * Gives the controller the services and the page size; called from StartApplication after the fxml file was loaded
     * The controller registers itself as an observer of both services and loads the first page
     *
     * @param service the service for users and friendships
     * @param serviceCereri the service for friend requests
     * @param marimePagina how many rows are shown on a page (page.size from config.properties)
     */
    public void setService(ReteaService service, CererePrietenieService serviceCereri, int marimePagina) {
        this.service = service;
        this.serviceCereri = serviceCereri;
        this.marimePagina = marimePagina;
        // * controllerul devine observator la ambele service-uri
        service.addObserver(this);
        serviceCereri.addObserver(this);
        incarcaUtilizatori();
    }

    /**
     * Called by the services after every change: the tables are reloaded
     *
     * @param event the event that describes the change
     */
    @Override
    public void update(EntityChangeEvent event) {
        // * orice s-ar fi schimbat, recitim pagina din baza de date
        incarcaUtilizatori();
    }

    private void incarcaUtilizatori() {
        // * tinem minte selectia ca sa o punem la loc dupa reincarcare
        Utilizator selectat = tabelUtilizatori.getSelectionModel().getSelectedItem();
        tabelUtilizatori.getSelectionModel().clearSelection();
        executa(() -> {
            Page<Utilizator> page = service.getUtilizatoriPePagina(new Pageable(pagina, marimePagina));
            totalPagini = numarPagini(page.getTotalNumberOfElements());
            // * pagina curenta nu mai exista (s-a sters ultimul utilizator de pe ea)
            if (pagina >= totalPagini) {
                pagina = totalPagini - 1;
                page = service.getUtilizatoriPePagina(new Pageable(pagina, marimePagina));
            }
            // * setAll schimba continutul listei, tabelul se actualizeaza
            modelUtilizatori.setAll(catreLista(page));
        });
        etichetaPagina.setText("Pagina " + (pagina + 1) + " din " + totalPagini);
        butonAnterioara.setDisable(pagina == 0);
        butonUrmatoarea.setDisable(pagina == totalPagini - 1);
        // * contains si select merg dupa equals, adica dupa id
        // * select porneste listener-ul din initialize
        if (selectat != null && modelUtilizatori.contains(selectat))
            tabelUtilizatori.getSelectionModel().select(selectat);
    }

    private void incarcaUtilizatorCurent() {
        Utilizator curent = tabelUtilizatori.getSelectionModel().getSelectedItem();
        if (curent == null) {
            etichetaCurent.setText("Utilizator curent: (selecteaza un utilizator din tabel)");
            modelPrieteni.clear();
            modelCereri.clear();
            etichetaPaginaPrieteni.setText("");
            return;
        }
        etichetaCurent.setText("Utilizator curent: " + curent);
        incarcaPrieteni();
        // * cererile nu sunt paginate
        executa(() -> modelCereri.setAll(serviceCereri.cereriPrimite(curent.getId())));
    }

    private void incarcaPrieteni() {
        Utilizator curent = tabelUtilizatori.getSelectionModel().getSelectedItem();
        if (curent == null)
            return;
        // * la fel ca la utilizatori
        executa(() -> {
            Page<Utilizator> page = service.getPrieteniPePagina(curent.getId(), new Pageable(paginaPrieteni, marimePagina));
            totalPaginiPrieteni = numarPagini(page.getTotalNumberOfElements());
            if (paginaPrieteni >= totalPaginiPrieteni) {
                paginaPrieteni = totalPaginiPrieteni - 1;
                page = service.getPrieteniPePagina(curent.getId(), new Pageable(paginaPrieteni, marimePagina));
            }
            modelPrieteni.setAll(catreLista(page));
        });
        etichetaPaginaPrieteni.setText("Pagina " + (paginaPrieteni + 1) + " din " + totalPaginiPrieteni);
        butonPrieteniAnterioara.setDisable(paginaPrieteni == 0);
        butonPrieteniUrmatoarea.setDisable(paginaPrieteni == totalPaginiPrieteni - 1);
    }

    @FXML
    private void onAnterioara() {
        pagina--;
        incarcaUtilizatori();
    }

    @FXML
    private void onUrmatoarea() {
        pagina++;
        incarcaUtilizatori();
    }

    @FXML
    private void onPrieteniAnterioara() {
        paginaPrieteni--;
        incarcaPrieteni();
    }

    @FXML
    private void onPrieteniUrmatoarea() {
        paginaPrieteni++;
        incarcaPrieteni();
    }

    @FXML
    private void onAdauga() {
        // * null = adaugare
        deschideFereastraEditare(null);
    }

    @FXML
    private void onModifica() {
        Utilizator selectat = tabelUtilizatori.getSelectionModel().getSelectedItem();
        if (selectat == null)
            return;
        deschideFereastraEditare(selectat);
    }

    @FXML
    private void onSterge() {
        Utilizator selectat = tabelUtilizatori.getSelectionModel().getSelectedItem();
        if (selectat == null)
            return;
        // * intai confirmarea
        if (!MessageAlert.showConfirmation(fereastra(), "Stergere utilizator",
                "Stergi utilizatorul " + selectat + ", cu prieteniile si cererile lui?"))
            return;
        // * nu reincarcam aici, vine prin update
        executa(() -> service.stergeUtilizator(selectat.getId()));
    }

    @FXML
    private void onStergePrietenie() {
        Utilizator curent = tabelUtilizatori.getSelectionModel().getSelectedItem();
        Utilizator prieten = tabelPrieteni.getSelectionModel().getSelectedItem();
        if (curent == null || prieten == null)
            return;
        executa(() -> service.stergePrietenie(curent.getId(), prieten.getId()));
    }

    @FXML
    private void onTrimiteCerere() {
        Utilizator curent = tabelUtilizatori.getSelectionModel().getSelectedItem();
        if (curent == null)
            return;
        Long idDestinatar;
        try {
            idDestinatar = Long.parseLong(campDestinatar.getText().trim());
        } catch (NumberFormatException e) {
            MessageAlert.showErrorMessage(fereastra(), "Id-ul destinatarului trebuie sa fie un numar!");
            return;
        }
        // * cererea o trimite utilizatorul curent
        executa(() -> {
            serviceCereri.trimiteCerere(curent.getId(), idDestinatar);
            campDestinatar.clear();
            MessageAlert.showMessage(fereastra(), Alert.AlertType.INFORMATION, "Cerere trimisa",
                    curent + " a trimis o cerere de prietenie utilizatorului cu id-ul " + idDestinatar + ".");
        });
    }

    @FXML
    private void onAccepta() {
        raspunde(StatusCerere.APPROVED);
    }

    @FXML
    private void onRespinge() {
        raspunde(StatusCerere.REJECTED);
    }

    private void raspunde(StatusCerere raspuns) {
        Utilizator curent = tabelUtilizatori.getSelectionModel().getSelectedItem();
        CerereDTO cerere = tabelCereri.getSelectionModel().getSelectedItem();
        if (curent == null || cerere == null)
            return;
        // * regulile (destinatar, PENDING) le verifica service-ul
        executa(() -> serviceCereri.raspundeLaCerere(cerere.getId(), curent.getId(), raspuns));
    }

    private void deschideFereastraEditare(Utilizator utilizator) {
        try {
            // * a doua fereastra, cu fxml-ul si controllerul ei
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/edit-utilizator-view.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setScene(new Scene(loader.load()));
            dialogStage.setTitle(utilizator == null ? "Adauga utilizator" : "Modifica utilizator");
            // * blocheaza fereastra principala pana se inchide
            dialogStage.initOwner(fereastra());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.setResizable(false);
            EditUtilizatorController controller = loader.getController();
            // * utilizatorul selectat sau null la adaugare
            controller.setService(service, dialogStage, utilizator);
            dialogStage.showAndWait();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(fereastra(), "Nu se poate deschide fereastra de editare: " + e.getMessage());
        }
    }

    private void executa(Runnable actiune) {
        // * Runnable = lambda fara parametri si fara rezultat
        // * exceptiile sunt tratate intr-un singur loc
        try {
            actiune.run();
        } catch (ValidationException | ServiceException e) {
            MessageAlert.showErrorMessage(fereastra(), e.getMessage());
        } catch (RepositoryException e) {
            // * ex: baza de date oprita
            MessageAlert.showErrorMessage(fereastra(), "Eroare la stocarea datelor: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            MessageAlert.showErrorMessage(fereastra(), "Date invalide: " + e.getMessage());
        }
    }

    private Stage fereastra() {
        // * nod -> scena -> fereastra
        return (Stage) tabelUtilizatori.getScene().getWindow();
    }

    private int numarPagini(int totalElemente) {
        // * rotunjire in sus, minim o pagina
        return Math.max(1, (totalElemente + marimePagina - 1) / marimePagina);
    }

    private static List<Utilizator> catreLista(Page<Utilizator> page) {
        // * Page are Iterable, setAll vrea o lista
        List<Utilizator> lista = new ArrayList<>();
        page.getElementsOnPage().forEach(lista::add);
        return lista;
    }
}
