package repository;

import domain.Entity;
import util.paging.Page;
import util.paging.Pageable;

/**
 * A repo that can also return the entities page by page
 *
 * @param <ID> the id type of the entity
 * @param <E> the type of the entity saved in the repo
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {
    // * extinde Repository: are tot CRUD-ul, plus o metoda; repo-urile care nu pagineaza raman doar Repository

    /**
     * @param pageable which page and how many entities are on a page, not null
     * @return the entities on the page (an empty page if the page is after the last one)
     * and the total number of entities
     * @throws IllegalArgumentException if pageable is null
     * @throws RepositoryException if the data cannot be read
     */
    Page<E> findAllOnPage(Pageable pageable);
}
