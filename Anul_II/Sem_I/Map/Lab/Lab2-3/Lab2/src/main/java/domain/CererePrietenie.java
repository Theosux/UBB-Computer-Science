package domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * A friend request sent by a user to another user, identified by a long id
 * Only the status of a request can change
 */
public class CererePrietenie extends Entity<Long> {

    // * id-urile celor doi utilizatori, ca la Prietenie
    private final Long from;
    private final Long to;
    private StatusCerere status;
    private final LocalDateTime date;

    /**
     * Creates a request with all the data (ex: read from the database); the id is set with setId
     *
     * @param from the id of the user who sent the request
     * @param to the id of the user who received the request
     * @param status the status of the request
     * @param date the date and time when the request was sent
     */
    public CererePrietenie(Long from, Long to, StatusCerere status, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Creates a new request: the status is PENDING and the date is the current one
     *
     * @param from the id of the user who sends the request
     * @param to the id of the user who receives the request
     */
    public CererePrietenie(Long from, Long to) {
        // * cerere noua, PENDING, cu data de acum
        this(from, to, StatusCerere.PENDING, LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
    }

    /**
     * @return the id of the user who sent the request
     */
    public Long getFrom() {
        return from;
    }

    /**
     * @return the id of the user who received the request
     */
    public Long getTo() {
        return to;
    }

    /**
     * @return the status of the request
     */
    public StatusCerere getStatus() {
        return status;
    }

    /**
     * @param status the new status of the request
     */
    public void setStatus(StatusCerere status) {
        this.status = status;
    }

    /**
     * @return the date and time when the request was sent
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * @return the request as text
     */
    @Override
    public String toString() {
        return getId() + ". " + from + " -> " + to + " (" + status + ", din " + date + ")";
    }
}
