package ir.ac.kntu.service.search;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.model.items.Book;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.items.Magazine;
import ir.ac.kntu.model.items.digitalresource.AudioBook;
import ir.ac.kntu.model.items.digitalresource.Ebook;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.exception.InvalidInputException;

import java.util.ArrayList;

public class AdvancedSearchService {

    public static ArrayList<String> performAdvancedSearch(SearchCriteria criteria) {
        if (criteria == null){
            throw new InvalidInputException("Criteria cannot be null");
        }

        ArrayList<String> results = new ArrayList<>();
        prepareCriteria(criteria);

        //POLYMORPHISM
        for (Item item : ItemRepository.getInstance().getAllItems()) {
            if (matches(item, criteria)) {
                results.add(item.toString());
            }
        }
        if (results.isEmpty()) {
            throw new DataNotFoundException("No items found matching your criteria.");
        }
        return results;
    }

    private static String clean(String str) {
        return (str != null && !str.isBlank()) ? str.toLowerCase().trim() : null;
    }

    private static void prepareCriteria(SearchCriteria criteria) {
        criteria.setKeyword(clean(criteria.getKeyword()));
        criteria.setCategory(clean(criteria.getCategory()));
        criteria.setAuthor(clean(criteria.getAuthor()));
        criteria.setFrequency(clean(criteria.getFrequency()));
        criteria.setFormat(clean(criteria.getFormat()));
        criteria.setNarrator(clean(criteria.getNarrator()));
    }

    private static boolean isTypeMatch(Item item, int choice) {
        if (choice == 1){
            return true;
        }
        return (choice == 2 && item instanceof Book) ||
                (choice == 3 && item instanceof Magazine) ||
                (choice == 4 && item instanceof Ebook) ||
                (choice == 5 && item instanceof AudioBook);
    }

    private static boolean matches(Item item, SearchCriteria criteria) {
        boolean typeMatches = criteria.getTypeChoice() == 1
                || isTypeMatch(item, criteria.getTypeChoice());
        return item.isActive()
                && typeMatches
                && item.containsKeyword(criteria.getKeyword())
                && item.matches(criteria);
    }
}










//    public static ArrayList<String> performAdvancedSearch(SearchCriteria criteria) {
//        ArrayList<String> results = new ArrayList<>();
//        ItemRepository itemRepository = ItemRepository.getInstance();
//        executeAdvancedSearch(itemRepository, criteria, results);
//        return results;
//    }
//
//    private static void executeAdvancedSearch(ItemRepository itemRepository, SearchCriteria searchCriteria, ArrayList<String> results) {
//        searchCriteria.setCategory(cleanKeyword(searchCriteria.getCategory()));
//        searchCriteria.setAuthor(cleanKeyword(searchCriteria.getAuthor()));
//        searchCriteria.setFrequency(cleanKeyword(searchCriteria.getFrequency()));
//        searchCriteria.setFormat(cleanKeyword(searchCriteria.getFormat()));
//        searchCriteria.setNarrator(cleanKeyword(searchCriteria.getNarrator()));
//
//        performAdvancedSearch(searchCriteria, results, itemRepository);
//    }
//
//    private static String cleanKeyword(String str) {
//        return (str != null && !str.isEmpty()) ? str.toLowerCase() : null;
//    }
//
//    private static void performAdvancedSearch(SearchCriteria criteria, ArrayList<String> results, ItemRepository itemRepository) {
//        checkAndSearchBooks(criteria, results, itemRepository);
//        checkAndSearchMagazines(criteria, results, itemRepository);
//        checkAndSearchEbooks(criteria, results, itemRepository);
//        checkAndSearchAudioBooks(criteria, results, itemRepository);
//    }
//
//    private static void checkAndSearchBooks(SearchCriteria criteria, ArrayList<String> res, ItemRepository repo) {
//        ArrayList<Book> books = new ArrayList<>();
//        for (Item item : repo.getAllItems()) {
//            if (item instanceof Book) {
//                books.add((Book) item);
//            }
//        }
//        if ((criteria.getTypeChoice() == 1 || criteria.getTypeChoice() == 2) && !books.isEmpty()) {
//            advSearchBooks(books, criteria, res);
//        }
//    }
//
//    private static void checkAndSearchMagazines(SearchCriteria criteria, ArrayList<String> res, ItemRepository repo) {
//        ArrayList<Magazine> magazines = new ArrayList<>();
//        for (Item item : repo.getAllItems()) {
//            if (item instanceof Magazine) {
//                magazines.add((Magazine) item);
//            }
//        }
//
//        if ((criteria.getTypeChoice() == 1 || criteria.getTypeChoice() == 3) && !magazines.isEmpty()) {
//            advSearchMagazines(magazines, criteria, res);
//        }
//    }
//
//    private static void checkAndSearchEbooks(SearchCriteria criteria, ArrayList<String> res, ItemRepository repo) {
//        ArrayList<Ebook> ebooks = new ArrayList<>();
//        for (Item item : repo.getAllItems()) {
//            if (item instanceof Ebook) {
//                ebooks.add((Ebook) item);
//            }
//        }
//
//        if ((criteria.getTypeChoice() == 1 || criteria.getTypeChoice() == 4) && !ebooks.isEmpty()) {
//            advSearchEbooks(ebooks, criteria, res);
//        }
//    }
//
//    private static void checkAndSearchAudioBooks(SearchCriteria criteria, ArrayList<String> res, ItemRepository repo) {
//        ArrayList<AudioBook> audioBooks = new ArrayList<>();
//        for (Item item : repo.getAllItems()) {
//            if (item instanceof AudioBook) {
//                audioBooks.add((AudioBook) item);
//            }
//        }
//        if ((criteria.getTypeChoice() == 1 || criteria.getTypeChoice() == 5) && !audioBooks.isEmpty()) {
//            advSearchAudioBooks(audioBooks, criteria, res);
//        }
//    }
//
//    private static boolean isMatchedBase(Item item, String targetCategory, int minYear, int maxYear) {
//        return (targetCategory == null || item.getCategory().toString().toLowerCase().contains(targetCategory))
//                && (minYear == -1 || item.getPublicationYear() >= minYear)
//                && (maxYear == -1 || item.getPublicationYear() <= maxYear);
//    }
//
//    private static boolean isMatchedRange(int value, int min, int max) {
//        return (min == -1 || value >= min)
//                && (max == -1 || value <= max);
//    }
//
//    private static void advSearchBooks(ArrayList<Book> books, SearchCriteria criteria, ArrayList<String> results) {
//        for (Book book : books) {
//            if (!isMatchedBase(book, criteria.getCategory(), criteria.getMinYear(), criteria.getMaxYear())) {
//                continue;
//            }
//            if (!isMatchedRange(book.getCountPage(), criteria.getMinPageOrDuration(), criteria.getMaxPageOrDuration())) {
//                continue;
//            }
//            if (criteria.getAuthor() != null && !book.getAuthor().toLowerCase().contains(criteria.getAuthor())) {
//                continue;
//            }
//            results.add("[Book] " + book.getTitle() + STR_AUTHOR + book.getAuthor() + STR_PAGES + book.getCountPage() + STR_CATEGORY + book.getCategory() + STR_YEAR + book.getPublicationYear() + STR_ID_OPEN + book.getId() + ")");
//        }
//    }
//
//    private static void advSearchMagazines(ArrayList<Magazine> magazines, SearchCriteria criteria, ArrayList<String> results) {
//        for (Magazine magazine : magazines) {
//            if (!isMatchedBase(magazine, criteria.getCategory(), criteria.getMinYear(), criteria.getMaxYear())) {
//                continue;
//            }
//            if (!isMatchedRange(magazine.getCountPage(), criteria.getMinPageOrDuration(), criteria.getMaxPageOrDuration())) {
//                continue;
//            }
//            if (criteria.getAuthor() != null && !magazine.getAuthor().toLowerCase().contains(criteria.getAuthor())) {
//                continue;
//            }
//            if (criteria.getFrequency() != null && !magazine.getPublicationFrequency().toString().toLowerCase().contains(criteria.getFrequency())) {
//                continue;
//            }
//            results.add("[Magazine] " + magazine.getTitle() + STR_AUTHOR + magazine.getAuthor() + STR_PAGES + magazine.getCountPage() + " | Frequency: " + magazine.getPublicationFrequency() + STR_CATEGORY + magazine.getCategory() + STR_YEAR + magazine.getPublicationYear() + STR_ID_OPEN + magazine.getId() + ")");
//        }
//    }
//
//    private static void advSearchEbooks(ArrayList<Ebook> ebooks, SearchCriteria criteria, ArrayList<String> results) {
//        for (Ebook ebook : ebooks) {
//            if (!isMatchedBase(ebook, criteria.getCategory(), criteria.getMinYear(), criteria.getMaxYear())) {
//                continue;
//            }
//            if (!isMatchedRange(ebook.getCountPage(), criteria.getMinPageOrDuration(), criteria.getMaxPageOrDuration())) {
//                continue;
//            }
//            if (criteria.getFormat() != null && !ebook.getEbookFormat().toString().toLowerCase().contains(criteria.getFormat())) {
//                continue;
//            }
//            results.add("[E-Book] " + ebook.getTitle() + STR_FORMAT + ebook.getEbookFormat() + STR_PAGES + ebook.getCountPage() + STR_SIZE + ebook.getSizeInMB() + STR_MB + STR_CATEGORY + ebook.getCategory() + STR_YEAR + ebook.getPublicationYear() + STR_ID_OPEN + ebook.getId() + ")");
//        }
//    }
//
//    private static void advSearchAudioBooks(ArrayList<AudioBook> audioBooks, SearchCriteria criteria, ArrayList<String> results) {
//        for (AudioBook audioBook : audioBooks) {
//            if (!isMatchedBase(audioBook, criteria.getCategory(), criteria.getMinYear(), criteria.getMaxYear())) {
//                continue;
//            }
//            if (!isMatchedRange(audioBook.getDurationInMinutes(), criteria.getMinPageOrDuration(), criteria.getMaxPageOrDuration())) {
//                continue;
//            }
//            if (criteria.getFormat() != null && !audioBook.getAudioBookFormat().toString().toLowerCase().contains(criteria.getFormat())) {
//                continue;
//            }
//            if (criteria.getNarrator() != null && !audioBook.getNarrator().toLowerCase().contains(criteria.getNarrator())) {
//                continue;
//            }
//            results.add("[AudioBook] " + audioBook.getTitle() + STR_FORMAT + audioBook.getAudioBookFormat() + " | Narrator: " + audioBook.getNarrator() + " | Duration: " + audioBook.getDurationInMinutes() + " mins" + STR_SIZE + audioBook.getSizeInMB() + STR_MB + STR_CATEGORY + audioBook.getCategory() + STR_YEAR + audioBook.getPublicationYear() + STR_ID_OPEN + audioBook.getId() + ")");
//        }
//    }
//
//    private static ArrayList<AudioBook> getAudioBooks(ArrayList<AudioBook> audioBooks) {
//        return audioBooks;
//    }



