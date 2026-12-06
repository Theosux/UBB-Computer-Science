package domain.validators;

import domain.CererePrietenie;

/**
 * Validator for friend requests: both user ids must be positive and different, the status and the date must exist
 */
public class CererePrietenieValidator implements Validator<CererePrietenie> {

    /**
     * @param c the request that has to be validated
     * @throws ValidationException if the request is null, an id is not positive, the ids are equal,
     * or the status or the date is missing
     */
    @Override
    public void validate(CererePrietenie c) {
        // * la fel ca PrietenieValidator
        if (c == null)
            throw new ValidationException("Cererea nu poate fi null!");

        Long from = c.getFrom();
        Long to = c.getTo();
        StringBuilder errors = new StringBuilder();
        if (from == null || from <= 0)
            errors.append("id expeditor invalid; ");
        if (to == null || to <= 0)
            errors.append("id destinatar invalid; ");
        if (from != null && from.equals(to))
            errors.append("un utilizator nu isi poate trimite cerere lui insusi; ");
        if (c.getStatus() == null)
            errors.append("statusul cererii nu exista; ");
        if (c.getDate() == null)
            errors.append("data cererii nu exista; ");

        if (!errors.isEmpty())
            throw new ValidationException(errors.toString().trim());
    }
}
