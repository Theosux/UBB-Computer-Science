package repository;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import util.paging.Page;
import util.paging.Pageable;

/**
 * A friendships repo that can also return the friends of a user page by page
 */
public interface PrietenieRepository extends Repository<Tuple<Long, Long>, Prietenie> {
    // * ca MovieRepository de la seminar: interfata pt o operatie in plus, implementata doar de repo-ul din baza de date

    /**
     * @param userId the id of the user, not null
     * @param pageable which page and how many friends are on a page, not null
     * @return the friends of the user on the page (an empty page if the page is after the last one)
     * and the total number of friends
     * @throws IllegalArgumentException if userId or pageable is null
     * @throws RepositoryException if the data cannot be read
     */
    Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable);
}
