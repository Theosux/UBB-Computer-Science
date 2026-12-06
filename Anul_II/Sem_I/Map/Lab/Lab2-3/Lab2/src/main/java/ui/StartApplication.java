package ui;

import controller.MessageAlert;
import controller.UtilizatorController;
import domain.CererePrietenie;
import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import domain.validators.CererePrietenieValidator;
import domain.validators.PrietenieValidator;
import domain.validators.UtilizatorValidator;
import domain.validators.ValidationException;
import domain.validators.Validator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.Repository;
import repository.RepositoryException;
import repository.factory.RepositoryFactory;
import service.CererePrietenieService;
import service.ReteaService;
import service.ServiceException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * The JavaFX application: reads the config, gets the repos from the factory, builds the services,
 * loads the main window and gives the services to its controller
 */
public class StartApplication extends Application {
    // * inlocuieste Main si consola

    /**
     * @param args cmd args (we don't use them)
     */
    public static void main(String[] args) {
        // * launch porneste JavaFX, care apeleaza start
        launch(args);
    }

    /**
     * Called by JavaFX after launch; if the app cannot start, a message is shown
     *
     * @param stage the main window, created by JavaFX
     * @throws IOException if the fxml file of the main window cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        // pornirea poate da erori pt config gresit, linie corupta, baza de date oprita
        try {
            // config
            Properties config = incarcaConfiguratie("/config.properties");
            RepositoryFactory factory = new RepositoryFactory(config);

            // regula noua de validare scrisa ca lambda, fara clasa noua si fara sa modificam UtilizatorValidator
            Validator<Utilizator> lungimeNume = u -> {
                // 50, nu 20: la demo trebuie sa incapa numele cu '); DROP TABLE users; --
                if (u.getFirstName().length() > 50 || u.getLastName().length() > 50)
                    throw new ValidationException("prenumele si numele au cel mult 50 de caractere;");
            };
            // andThen: intai regulile vechi (care verifica si null), apoi lungimea
            Validator<Utilizator> validatorUtilizatori = new UtilizatorValidator().andThen(lungimeNume);

            // main nu mai face new pe repo-uri concrete, le cere de la factory (tipul e doar interfata Repository)
            Repository<Long, Utilizator> repoUtilizatori =
                    factory.createUtilizatorRepository(validatorUtilizatori);
            Repository<Tuple<Long, Long>, Prietenie> repoPrietenii =
                    factory.createPrietenieRepository(new PrietenieValidator());
            // * repo-ul pt cereri
            Repository<Long, CererePrietenie> repoCereri =
                    factory.createCererePrietenieRepository(new CererePrietenieValidator());

            ReteaService service = new ReteaService(repoUtilizatori, repoPrietenii);
            // * service-ul de cereri are nevoie de toate cele trei repo-uri
            CererePrietenieService serviceCereri =
                    new CererePrietenieService(repoUtilizatori, repoPrietenii, repoCereri);

            // * load creeaza fereastra din fxml si controllerul ei
            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("/views/utilizatori-view.fxml"));
            stage.setScene(new Scene(loader.load()));
            // * controllerul primeste service-urile prin setter
            UtilizatorController controller = loader.getController();
            controller.setService(service, serviceCereri, marimePagina(config));
            stage.setTitle("Retea de socializare");
            stage.show();
        } catch (RepositoryException | ServiceException e) {
            // * null = inca nu exista fereastra parinte
            MessageAlert.showErrorMessage(null, "Aplicatia nu poate porni: " + e.getMessage());
        }
    }

    /**
     * reads the page size from the config
     *
     * @param config the properties read from config.properties
     * @return the value of page.size
     * @throws RepositoryException if page.size is missing or is not a number
     */
    private static int marimePagina(Properties config) {
        // ca la cheile din RepositoryFactory: cheie lipsa sau gresita = mesaj clar la pornire
        String value = config.getProperty("page.size");
        if (value == null || value.isBlank())
            throw new RepositoryException("Lipseste cheia page.size din config.properties");
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new RepositoryException("page.size trebuie sa fie un numar: " + value, e);
        }
    }

    /**
     * loads the config file
     *
     * @param resursa the name of the resource file
     * @return the properties read from the file
     * @throws RepositoryException if the resources don't exist or cannot be read
     */
    private static Properties incarcaConfiguratie(String resursa) {
        // getResourceAsStream cauta fisierul in classpath, try-with-resources il inchide singur

        try (InputStream in = StartApplication.class.getResourceAsStream(resursa)) {
            if (in == null)
                throw new RepositoryException("Nu exista fisierul de configurare " + resursa);
            Properties config = new Properties();
            config.load(in);
            return config;
        } catch (IOException e) {
            throw new RepositoryException("Nu se poate citi fisierul de configurare " + resursa, e);
        }
    }
}
