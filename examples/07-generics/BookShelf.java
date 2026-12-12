import java.util.ArrayList;
import java.util.List;

public class BookShelf<T> {
    private final List<T> books = new ArrayList<>();

    void add(T book) {
        books.add(book);
    }

    T get(int index) {
        return books.get(index);
    }

    static <T> void copyTo(BookShelf<? extends T> source, BookShelf<? super T> target) {
        target.books.addAll(source.books);
    }

    public static void main(String[] args) {
        BookShelf<String> titles = new BookShelf<>();
        titles.add("The Blue Umbrella");
        titles.add("Malgudi Days");

        String first = titles.get(0);
        System.out.println("First title: " + first);

        BookShelf<CharSequence> catalogue = new BookShelf<>();
        copyTo(titles, catalogue);
        System.out.println("Catalogue: " + catalogue.books);

        BookShelf<Integer> bookIds = new BookShelf<>();
        bookIds.add(104);
        System.out.println("First book ID: " + bookIds.get(0));
    }
}
