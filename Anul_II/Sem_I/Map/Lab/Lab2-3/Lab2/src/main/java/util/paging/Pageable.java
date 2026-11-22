package util.paging;

/**
 * The request for a page: which page (numbered from 0) and how many elements are on a page
 */
public class Pageable {

    private final int pageNumber;
    private final int pageSize;

    /**
     * @param pageNumber the number of the page, the first page is 0
     * @param pageSize how many elements are on a page
     */
    public Pageable(int pageNumber, int pageSize) {
        // * doar retine cererea; valorile gresite (pagina < 0, marime <= 0) le verifica service-ul
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * @return the number of the page, the first page is 0
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * @return how many elements are on a page
     */
    public int getPageSize() {
        return pageSize;
    }
}
