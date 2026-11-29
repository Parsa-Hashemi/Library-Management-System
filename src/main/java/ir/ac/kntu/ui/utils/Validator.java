package ir.ac.kntu.ui.utils;

import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.PublicationFrequency;
import ir.ac.kntu.model.items.digitalresource.AudioBookFormat;
import ir.ac.kntu.model.items.digitalresource.EbookFormat;

import java.time.Year;
import java.util.regex.*;

public class Validator {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(0|98|\\+98)9\\d{9}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s]+$");
    private static final Pattern ISBN_PATTERN = Pattern.compile("^(978|979)\\d{10}$");
    private static final Pattern ISSN_PATTERN = Pattern.compile("^\\d{4}-\\d{3}[0-9A-Z]$");
    private static final Pattern MEMBER_ID_PATTERN = Pattern.compile("^(FAC|STU|GST)-\\d{6}$");
    private static final Pattern ITEM_ID_PATTERN = Pattern.compile("^(EBK|MAG|BOK|AUD)-\\d{8}$");
    private static final Pattern NUMERIC_PATTERN = Pattern.compile("^\\d+$");
    private static final Pattern SUPPORTER_ID=Pattern.compile("^SUP-\\d{4}$");
    private static final Pattern MANAGER_ID=Pattern.compile("^MGR-\\d{4}$");
    private static final Pattern DATE_PATTERN = Pattern.compile("^(\\d{4})-(\\d{2})-(\\d{2})$");
    private static final Pattern DOUBLE_PATTERN = Pattern.compile("^\\d+(\\.\\d+)?$");
    private static final Pattern ID_PATTERN = Pattern.compile("^(\\D{3})-\\d{8}$");

    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static boolean isValidManagerId(String id){
        return id!=null && MANAGER_ID.matcher(id).matches();
    }

    public static boolean isValidSupporterId(String id){
        return id!=null && SUPPORTER_ID.matcher(id).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name).matches();
    }

    public static boolean isValidCount(int number) {
        return number >= 0;
    }

    public static boolean isValidISBN(String isbn) {
        return isbn != null && ISBN_PATTERN.matcher(isbn).matches();
    }

    public static boolean isValidISSN(String issn) {
        return issn != null && ISSN_PATTERN.matcher(issn).matches();
    }

    public static boolean isValidDownloadUrl(String url) {
        return url != null && url.startsWith("https://");
    }

    public static boolean isValidMemberId(String memberId) {
        return memberId != null && MEMBER_ID_PATTERN.matcher(memberId).matches();
    }

    public static boolean isValidItemId(String itemId) {
        return itemId != null && ITEM_ID_PATTERN.matcher(itemId).matches();
    }

    public static boolean isValidPublishYear(int year) {
        return year >= 1450 && year <= Year.now().getValue();
    }

    public static boolean isNumeric(String choice) {
        return choice != null && !choice.isEmpty() && NUMERIC_PATTERN.matcher(choice).matches();
    }

    public static boolean isDouble(String temp) {
        return temp != null && !temp.isEmpty() && DOUBLE_PATTERN.matcher(temp).matches();
    }

    public static boolean isDate(String date) {
        if (date == null || date.isEmpty()) {
            return false;
        }
        Matcher dateMatcher = DATE_PATTERN.matcher(date);
        if (dateMatcher.matches()) {
            int year = Integer.parseInt(dateMatcher.group(1));
            int month = Integer.parseInt(dateMatcher.group(2));
            int day = Integer.parseInt(dateMatcher.group(3));

            return year >= 1450 && year <= Year.now().getValue() &&
                    month >= 1 && month <= 12 &&
                    day >= 1 && day <= 31;
        }
        return false;
    }

    public static <T extends Enum<T>> boolean isValidEnum(String value, Class<T> enumClass) {
        if(value==null || value.isEmpty()){
            return false;
        }
        for(T enumItem:enumClass.getEnumConstants()){
            if(enumItem.toString().equals(value)){
                return true;
            }
        }
        return false;
    }

    public static boolean isCategory(String category) {
        return isValidEnum(category,Category.class);
    }

    public static boolean isFrequency(String frequency) {
        return isValidEnum(frequency,PublicationFrequency.class);
    }

    public static boolean isFormatEbook(String format) {
        return isValidEnum(format,EbookFormat.class);
    }

    public static boolean isFormatAudioBook(String format) {
        return isValidEnum(format, AudioBookFormat.class);
    }

    private static boolean isPatternMatch(String input, String prefix) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        Matcher matcher = ID_PATTERN.matcher(input);
        return matcher.matches() && prefix.equals(matcher.group(1));
    }

    public static boolean isBookPattern(String book) {
        return isPatternMatch(book, "BOK");
    }

    public static boolean isAudioPattern(String book) {
        return isPatternMatch(book, "AUD");
    }

    public static boolean isEbookPattern(String book) {
        return isPatternMatch(book, "EBK");
    }

    public static boolean isMagPattern(String book) {
        return isPatternMatch(book, "MAG");
    }


//    public static boolean isBookPattern(String book) {
//        if (book == null || book.isEmpty()) {
//            return false;
//        }
//        Matcher matcher = ID_PATTERN.matcher(book);
//        return matcher.matches() && "BOK".equals(matcher.group(1));
//    }

//    public static boolean isAudioPattern(String book) {
//        if (book == null || book.isEmpty()) {
//            return false;
//        }
//        Matcher matcher = ID_PATTERN.matcher(book);
//        return matcher.matches() && "AUD".equals(matcher.group(1));
//    }
//
//    public static boolean isEbookPattern(String book) {
//        if (book == null || book.isEmpty()) {
//            return false;
//        }
//        Matcher matcher = ID_PATTERN.matcher(book);
//        return matcher.matches() && "EBK".equals(matcher.group(1));
//    }
//
//    public static boolean isMagPattern(String book) {
//        if (book == null || book.isEmpty()) {
//            return false;
//        }
//        Matcher matcher = ID_PATTERN.matcher(book);
//        return matcher.matches() && "MAG".equals(matcher.group(1));
//    }
}