package dto;

import domain.StatusCerere;

import java.time.LocalDateTime;

/**
 * A received friend request, as it is shown in the table: with the name of the sender, not only the id
 * It only carries data from the service to the GUI; it is not saved anywhere
 */
public class CerereDTO {
    // * DTO de afisare, cererea + numele expeditorului
    // * getterii sunt folositi de PropertyValueFactory

    private final Long id;
    private final String expeditor;
    private final StatusCerere status;
    private final LocalDateTime data;

    /**
     * @param id the id of the request
     * @param expeditor the user who sent the request, as text
     * @param status the status of the request
     * @param data the date and time when the request was sent
     */
    public CerereDTO(Long id, String expeditor, StatusCerere status, LocalDateTime data) {
        this.id = id;
        this.expeditor = expeditor;
        this.status = status;
        this.data = data;
    }

    /**
     * @return the id of the request
     */
    public Long getId() {
        return id;
    }

    /**
     * @return the user who sent the request, as text
     */
    public String getExpeditor() {
        return expeditor;
    }

    /**
     * @return the status of the request
     */
    public StatusCerere getStatus() {
        return status;
    }

    /**
     * @return the date and time when the request was sent
     */
    public LocalDateTime getData() {
        return data;
    }
}
