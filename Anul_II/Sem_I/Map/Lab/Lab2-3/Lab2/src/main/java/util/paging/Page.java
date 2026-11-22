package util.paging;

/**
 * One page of results: the elements on the page and how many elements there are in total
 *
 * @param <E> the type of the elements
 */
public class Page<E> {

    private final Iterable<E> elementsOnPage;
    private final int totalNumberOfElements;

    /**
     * @param elementsOnPage the elements on this page
     * @param totalNumberOfElements the number of elements on all the pages
     */
    public Page(Iterable<E> elementsOnPage, int totalNumberOfElements) {
        // * totalul e pentru toate paginile: din el se calculeaza "Pagina x din y"
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * @return the elements on this page
     */
    public Iterable<E> getElementsOnPage() {
        return elementsOnPage;
    }

    /**
     * @return the number of elements on all the pages
     */
    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }
}
