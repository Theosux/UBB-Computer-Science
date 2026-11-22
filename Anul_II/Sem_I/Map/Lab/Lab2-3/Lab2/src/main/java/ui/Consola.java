package ui;

import domain.CriteriiUtilizator;
import domain.Utilizator;
import domain.validators.ValidationException;
import service.ReteaService;
import service.ServiceException;
import repository.RepositoryException;
import util.paging.Page;
import util.paging.Pageable;

import java.util.Scanner;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * the console interface, menu, options, prints; the errors are caught here
 */
public class Consola {

    private final ReteaService service;
    private final Scanner scanner = new Scanner(System.in);
    private final int marimePagina;

    /**
     * @param service used for operations
     * @param marimePagina how many users are shown on a page (page.size from config.properties)
     */
    public Consola(ReteaService service, int marimePagina) {
        this.service = service;
        // * marimea paginii vine din config, prin Main
        this.marimePagina = marimePagina;
    }

    /**
     * runs the menu until the user picks 0
     */
    public void run() {
        boolean ruleaza = true;
        while (ruleaza) {
            afiseazaMeniu();
            String optiune = scanner.nextLine().trim();
            try {
                switch (optiune) {
                    case "1":
                        adaugaUtilizator();
                        break;
                    case "2":
                        stergeUtilizator();
                        break;
                    case "3":
                        adaugaPrietenie();
                        break;
                    case "4":
                        stergePrietenie();
                        break;
                    case "5":
                        afiseazaUtilizatori();
                        break;
                    case "6":
                        System.out.println("Numar de comunitati: " + service.numarComunitati());
                        break;
                    case "7":
                        System.out.println("Cea mai sociabila comunitate: " + service.ceaMaiSociabilaComunitate());
                        break;
                    case "8":
                        cautaUtilizatori();
                        break;
                    case "9":
                        modificaUtilizator();
                        break;
                    case "10":
                        afiseazaUtilizatoriPePagini();
                        break;
                    case "11":
                        afiseazaPrieteniPePagini();
                        break;
                    case "0":
                        ruleaza = false;
                        break;
                    default:
                        System.out.println("Optiune invalida!");
                }
            } catch (ValidationException | ServiceException e) {
                System.out.println("Eroare: " + e.getMessage());
            } catch (RepositoryException e) {   // Prindem si din repo
                // mesajul spune ce s-a intamplat (ex: baza de date oprita, constrangere incalcata), fara stack trace
                System.out.println("Eroare la stocarea datelor: " + e.getMessage());
            }
            catch (NumberFormatException e) {
                System.out.println("Eroare: id-ul trebuie sa fie un numar!");
            }
            catch (IllegalArgumentException e) {
                // * dupa NumberFormatException, care e tot o IllegalArgumentException; ex: page.size <= 0
                System.out.println("Eroare: " + e.getMessage());
            }
        }
    }
    private void afiseazaMeniu() {
        System.out.println();
        System.out.println("1. Adauga utilizator");
        System.out.println("2. Sterge utilizator");
        System.out.println("3. Adauga prieten");
        System.out.println("4. Sterge prieten");
        System.out.println("5. Afiseaza utilizatorii si prietenii lor");
        System.out.println("6. Numar de comunitati");
        System.out.println("7. Cea mai sociabila comunitate");
        System.out.println("8. Cauta utilizatorii dupa nume");
        System.out.println("9. Modifica utilizator");
        System.out.println("10. Utilizatorii, pe pagini");
        System.out.println("11. Prietenii unui utilizator, pe pagini");
        System.out.println("0. Iesire");
        System.out.print("Optiune: ");
    }

    private void adaugaUtilizator() {
        System.out.print("Prenume: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Nume: ");
        String lastName = scanner.nextLine().trim();
        System.out.println("Adaugat: " + service.adaugaUtilizator(firstName, lastName));
    }

    private void modificaUtilizator() {
        Long id = citesteId("Id utilizator: ");
        System.out.print("Prenume nou: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Nume nou: ");
        String lastName = scanner.nextLine().trim();
        System.out.println("Modificat: " + service.modificaUtilizator(id, firstName, lastName));
    }

    private void stergeUtilizator() {
        Long id = citesteId("Id utilizator: ");
        System.out.println("Sters: " + service.stergeUtilizator(id));
    }

    private void adaugaPrietenie() {
        Long id1 = citesteId("Id primul utilizator: ");
        Long id2 = citesteId("Id al doilea utilizator: ");
        service.adaugaPrietenie(id1, id2);
        System.out.println("Prietenie adaugata.");
    }

    private void stergePrietenie() {
        Long id1 = citesteId("Id primul utilizator: ");
        Long id2 = citesteId("Id al doilea utilizator: ");
        service.stergePrietenie(id1, id2);
        System.out.println("Prietenie stearsa.");
    }

    private void afiseazaUtilizatori() {
        // Iterable.forEach cu o lambda in loc de for-each
        service.getUtilizatori().forEach(u -> System.out.println("  " + u + " | prieteni: " + u.getFriends()));
    }

    private Long citesteId(String mesaj) {
        System.out.print(mesaj);
        return Long.parseLong(scanner.nextLine().trim());
    }

    private void cautaUtilizatori() {
        // criteriile vin din CriteriiUtilizator si se combina cu or, and, negate, Predicate.not
        // un criteriu nou = o lambda noua aici, fara metoda noua in repository
        System.out.print("Nume: ");
        String nume = scanner.nextLine().trim();
        afiseaza("Cu numele " + nume + " sau prenumele care incepe cu " + nume, service.cautaUtilizatori(
                CriteriiUtilizator.areNumele(nume).or(CriteriiUtilizator.prenumeleIncepeCu(nume))));
        afiseaza("Cu numele " + nume + " si cel putin 2 prieteni", service.cautaUtilizatori(
                CriteriiUtilizator.areNumele(nume).and(CriteriiUtilizator.areCelPutinPrieteni(2))));
        afiseaza("Fara numele " + nume, service.cautaUtilizatori(
                CriteriiUtilizator.areNumele(nume).negate()));
        // CriteriiUtilizator::faraPrieteni = referinta la o metoda statica; Predicate.not ii da tipul Predicate
        afiseaza("Cu cel putin un prieten", service.cautaUtilizatori(
                Predicate.not(CriteriiUtilizator::faraPrieteni)));
    }

    private void afiseaza(String titlu, List<Utilizator> utilizatori) {
        System.out.println(titlu + ":");
        // System.out::println = referinta la metoda unui obiect anume (u -> System.out.println(u))
        utilizatori.forEach(System.out::println);
    }

    private void afiseazaUtilizatoriPePagini() {
        // * service::getUtilizatoriPePagina = referinta la metoda unui obiect anume (pageable -> service.getUtilizatoriPePagina(pageable))
        navigheaza("Utilizatorii", service::getUtilizatoriPePagina);
    }

    private void afiseazaPrieteniPePagini() {
        Long id = citesteId("Id utilizator: ");
        // * lambda foloseste id-ul, o variabila locala effectively final
        navigheaza("Prietenii utilizatorului " + id, pageable -> service.getPrieteniPePagina(id, pageable));
    }

    private void navigheaza(String titlu, Function<Pageable, Page<Utilizator>> cerePagina) {
        // * cerePagina aduce o pagina (de utilizatori sau de prieteni), deci navigarea e scrisa o singura data
        int pagina = 0;
        while (true) {
            // * la fiecare pas cerem pagina din nou: numarul de pagini e mereu cel din baza de date
            Page<Utilizator> page = cerePagina.apply(new Pageable(pagina, marimePagina));
            int totalPagini = numarPagini(page.getTotalNumberOfElements());
            System.out.println(titlu + " - Pagina " + (pagina + 1) + " din " + totalPagini + ":");
            if (page.getTotalNumberOfElements() == 0)
                System.out.println("  (niciunul)");
            page.getElementsOnPage().forEach(u -> System.out.println("  " + u));
            System.out.print("n = urmatoarea, p = precedenta, 0 = inapoi la meniu: ");
            switch (scanner.nextLine().trim()) {
                case "n":
                    if (pagina + 1 < totalPagini)
                        pagina++;
                    else
                        System.out.println("Este ultima pagina.");
                    break;
                case "p":
                    if (pagina > 0)
                        pagina--;
                    else
                        System.out.println("Este prima pagina.");
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Comanda invalida!");
            }
        }
    }

    private int numarPagini(int totalElemente) {
        // * impartire rotunjita in sus: 7 utilizatori, cate 3 pe pagina -> 3 pagini
        // * fara elemente (ex: un utilizator fara prieteni) tot o pagina, goala: "Pagina 1 din 1"
        return Math.max(1, (totalElemente + marimePagina - 1) / marimePagina);
    }
}
