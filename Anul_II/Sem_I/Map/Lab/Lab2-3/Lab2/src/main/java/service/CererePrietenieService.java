package service;

import domain.CererePrietenie;
import domain.Prietenie;
import domain.StatusCerere;
import domain.Tuple;
import domain.Utilizator;
import dto.CerereDTO;
import repository.Repository;
import utils.events.ChangeEventType;
import utils.events.EntityChangeEvent;
import utils.observer.Observable;
import utils.observer.Observer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The logic of the friend requests: sending a request and answering it
 * A friendship is saved only when the invited user approves the request
 * The service is Observable: the observers are notified after every change
 */
public class CererePrietenieService implements Observable<EntityChangeEvent> {

    private final Repository<Long, Utilizator> repoUtilizatori;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenii;
    private final Repository<Long, CererePrietenie> repoCereri;
    // * observatorii, service-ul ii stie doar ca Observer
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

    /**
     * @param repoUtilizatori the users repo
     * @param repoPrietenii the friendships repo
     * @param repoCereri the friend requests repo
     */
    public CererePrietenieService(Repository<Long, Utilizator> repoUtilizatori,
                                  Repository<Tuple<Long, Long>, Prietenie> repoPrietenii,
                                  Repository<Long, CererePrietenie> repoCereri) {
        this.repoUtilizatori = repoUtilizatori;
        this.repoPrietenii = repoPrietenii;
        this.repoCereri = repoCereri;
    }

    /**
     * Sends a friend request; the request is saved with the status PENDING
     *
     * @param from the id of the user who sends the request
     * @param to the id of the invited user
     * @return the saved request, with the id received from the storage
     * @throws ServiceException if the request is sent to the same user, a user doesn't exist,
     * the two users are already friends, or there is already a PENDING request between them (in any direction)
     * @throws IllegalArgumentException if an id is null
     * @throws repository.RepositoryException if the data cannot be read or persisted
     */
    public CererePrietenie trimiteCerere(Long from, Long to) {
        // * nu catre sine
        if (from != null && from.equals(to))
            throw new ServiceException("Nu poti trimite o cerere de prietenie catre tine!");
        gasesteUtilizator(from);
        gasesteUtilizator(to);
        // * nu catre un prieten, Prietenie pune id-urile in ordine deci (1, 2) = (2, 1)
        if (repoPrietenii.findOne(new Prietenie(from, to).getId()) != null)
            throw new ServiceException("Utilizatorii " + from + " si " + to + " sunt deja prieteni!");
        // * nu exista deja o cerere PENDING intre cei doi, in orice sens
        // * findAll cu criteriu, de la lab 4
        List<CererePrietenie> inAsteptare = repoCereri.findAll(
                c -> c.getStatus() == StatusCerere.PENDING && esteIntre(c, from, to));
        if (!inAsteptare.isEmpty())
            throw new ServiceException("Exista deja o cerere in asteptare intre utilizatorii " + from + " si " + to + "!");

        CererePrietenie cerere = new CererePrietenie(from, to);
        // * save pune id-ul generat pe cerere
        repoCereri.save(cerere);
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, cerere));
        return cerere;
    }

    /**
     * Answers a PENDING request; if the answer is APPROVED, the friendship is saved
     *
     * @param idCerere the id of the request
     * @param idUtilizator the id of the user who answers (must be the one who received the request)
     * @param raspuns the answer: APPROVED or REJECTED
     * @return the request, with the new status
     * @throws IllegalArgumentException if the answer is not APPROVED or REJECTED, or an id is null
     * @throws ServiceException if the request doesn't exist, the user is not the one who received it,
     * or the request was already answered
     * @throws repository.RepositoryException if the data cannot be read or persisted
     */
    public CererePrietenie raspundeLaCerere(Long idCerere, Long idUtilizator, StatusCerere raspuns) {
        if (raspuns != StatusCerere.APPROVED && raspuns != StatusCerere.REJECTED)
            throw new IllegalArgumentException("raspunsul trebuie sa fie APPROVED sau REJECTED!");
        // * repo-ul intoarce null daca nu exista, ca la gasesteUtilizator
        CererePrietenie cerere = Optional.ofNullable(repoCereri.findOne(idCerere))
                .orElseThrow(() -> new ServiceException("Nu exista cererea cu id-ul " + idCerere + "!"));
        // * doar destinatarul raspunde
        if (!cerere.getTo().equals(idUtilizator))
            throw new ServiceException("Doar utilizatorul care a primit cererea poate raspunde la ea!");
        // * o singura data
        if (cerere.getStatus() != StatusCerere.PENDING)
            throw new ServiceException("La aceasta cerere s-a raspuns deja (" + cerere.getStatus() + ")!");

        // * intai prietenia, apoi statusul
        if (raspuns == StatusCerere.APPROVED)
            repoPrietenii.save(new Prietenie(cerere.getFrom(), cerere.getTo()));
        cerere.setStatus(raspuns);
        repoCereri.update(cerere);
        notifyObservers(new EntityChangeEvent(ChangeEventType.UPDATE, cerere));
        return cerere;
    }

    /**
     * @param idUtilizator the id of the user
     * @return the requests received by the user (with any status), ordered as in the repo, ready to be shown
     * @throws ServiceException if there is no user with that id
     * @throws IllegalArgumentException if the id is null
     * @throws repository.RepositoryException if the data cannot be read
     */
    public List<CerereDTO> cereriPrimite(Long idUtilizator) {
        gasesteUtilizator(idUtilizator);
        // * cererile primite de utilizator, fiecare devine un DTO cu numele expeditorului
        return repoCereri.findAll(c -> c.getTo().equals(idUtilizator)).stream()
                .map(c -> new CerereDTO(c.getId(), gasesteUtilizator(c.getFrom()).toString(), c.getStatus(), c.getDate()))
                .collect(Collectors.toList());
    }

    private static boolean esteIntre(CererePrietenie c, Long id1, Long id2) {
        // * cererea e intre cei doi, oricine a trimis-o
        return (c.getFrom().equals(id1) && c.getTo().equals(id2))
                || (c.getFrom().equals(id2) && c.getTo().equals(id1));
    }

    private Utilizator gasesteUtilizator(Long id) {
        // * ca in ReteaService
        return Optional.ofNullable(repoUtilizatori.findOne(id))
                .orElseThrow(() -> new ServiceException("Nu exista utilizatorul cu id-ul " + id + "!"));
    }

    /**
     * @param observer the observer that will be notified after every change
     */
    @Override
    public void addObserver(Observer<EntityChangeEvent> observer) {
        observers.add(observer);
    }

    /**
     * @param observer the observer that will not be notified anymore
     */
    @Override
    public void removeObserver(Observer<EntityChangeEvent> observer) {
        observers.remove(observer);
    }

    /**
     * @param event the event sent to all the registered observers
     */
    @Override
    public void notifyObservers(EntityChangeEvent event) {
        // * fiecare observator face ce are de facut in update
        observers.forEach(observer -> observer.update(event));
    }
}
