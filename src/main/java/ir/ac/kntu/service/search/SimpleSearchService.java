package ir.ac.kntu.service.search;


import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.repository.ItemRepository;

import java.util.ArrayList;

public class SimpleSearchService {

    public static ArrayList<String> perform(String keyword) {
        if (keyword == null){
            throw new InvalidInputException("Keyword cannot be null");
        }

        ArrayList<String> results = new ArrayList<>();
        String key = keyword.toLowerCase();

        for (Item item : ItemRepository.getInstance().getAllItems()) {
            if (item.isActive() && item.containsKeyword(key)) {
                results.add(item.toString());
            }
        }

        if (results.isEmpty()) {
            throw new DataNotFoundException("No results found for: " + keyword);
        }
        return results;
    }






//    public static ArrayList<String> perform(String keyword) {
//        ArrayList<String> results = new ArrayList<>();
//        ItemRepository repo = ItemRepository.getInstance();
//
//        searchBooksSimple(repo, keyword, results);
//        searchMagazinesSimple(repo, keyword, results);
//        searchEbooksSimple(repo, keyword, results);
//        searchAudioBooksSimple(repo, keyword, results);
//
//        return results;
//    }
//
//    private static void searchBooksSimple(ItemRepository itemRepository, String keyword, ArrayList<String> results) {
//        ArrayList<Book> books = new ArrayList<>();
//        for (Item item : itemRepository.getAllItems()) {
//            if (item instanceof Book) {
//                books.add((Book) item);
//            }
//        }
//        if (books.isEmpty()) {
//            return;
//        }
//
//        for (Book book : books) {
//            if (keyword.isEmpty() || book.getTitle().toLowerCase().contains(keyword)) {
//                results.add("[Book] " + book.getTitle() + STR_AUTHOR + book.getAuthor() + " | Category: " + book.getCategory() + " | Author: " + book.getAuthor());
//            }
//        }
//
//    }
//
//    private static void searchMagazinesSimple(ItemRepository itemRepository, String keyword, ArrayList<String> results) {
//        ArrayList<Magazine> magazines = new ArrayList<>();
//        for (Item item : itemRepository.getAllItems()) {
//            if (item instanceof Magazine) {
//                magazines.add((Magazine) item);
//            }
//        }
//        if (magazines.isEmpty()) {
//            return;
//        }
//
//        for (Magazine magazine : magazines) {
//            if (keyword.isEmpty() || magazine.getTitle().toLowerCase().contains(keyword)) {
//                results.add("[Magazine] " + magazine.getTitle() + STR_AUTHOR + magazine.getAuthor() + " | ISSN: " + magazine.getISSN() + STR_PAGES + magazine.getCountPage() + " | Frequency: " + magazine.getPublicationFrequency() + STR_CATEGORY + magazine.getCategory() + STR_YEAR + magazine.getPublicationYear() + STR_AVAILABLE + magazine.getCopiesAvailable() + STR_COPIES + magazine.getId() + ")");
//            }
//        }
//
//    }
//
//    private static void searchEbooksSimple(ItemRepository itemRepository, String keyword, ArrayList<String> results) {
//        ArrayList<Ebook> ebooks = new ArrayList<>();
//        for (Item item : itemRepository.getAllItems()) {
//            if (item instanceof Ebook) {
//                ebooks.add((Ebook) item);
//            }
//        }
//        if (ebooks.isEmpty()) {
//            return;
//        }
//        for (Ebook ebook : ebooks) {
//            if (keyword.isEmpty() || ebook.getTitle().toLowerCase().contains(keyword)) {
//                results.add("[E-Book] " + ebook.getTitle() + STR_FORMAT + ebook.getEbookFormat() + STR_PAGES + ebook.getCountPage() + STR_SIZE + ebook.getSizeInMB() + STR_MB + STR_URL + ebook.getDownloadUrl() + STR_CATEGORY + ebook.getCategory() + STR_YEAR + ebook.getPublicationYear() + STR_AVAILABLE + ebook.getCopiesAvailable() + STR_COPIES + ebook.getId() + ")");
//            }
//        }
//
//    }
//
//    private static void searchAudioBooksSimple(ItemRepository itemRepository, String keyword, ArrayList<String> results) {
//        ArrayList<AudioBook> audioBooks = new ArrayList<>();
//        for (Item item : itemRepository.getAllItems()) {
//            if (item instanceof AudioBook) {
//                audioBooks.add((AudioBook) item);
//            }
//        }
//        if (audioBooks.isEmpty()) {
//            return;
//        }
//        for (AudioBook audioBook : audioBooks) {
//            if (keyword.isEmpty() || audioBook.getTitle().toLowerCase().contains(keyword)) {
//                results.add("[AudioBook] " + audioBook.getTitle() + STR_FORMAT + audioBook.getAudioBookFormat() + " | Narrator: " + audioBook.getNarrator() + " | Duration: " + audioBook.getDurationInMinutes() + " mins" + STR_SIZE + audioBook.getSizeInMB() + STR_MB + STR_URL + audioBook.getDownloadUrl() + STR_CATEGORY + audioBook.getCategory() + STR_YEAR + audioBook.getPublicationYear() + STR_AVAILABLE + audioBook.getCopiesAvailable() + STR_COPIES + audioBook.getId() + ")");
//            }
//        }
//
//    }
}
