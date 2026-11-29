package ir.ac.kntu.service.system;

import ir.ac.kntu.model.finance.Transaction;
import ir.ac.kntu.model.finance.TransactionType;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.repository.ReservationRepository;
import ir.ac.kntu.repository.UserRepository;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class DashboardStatisticsService {
    private static final String FINE_PAYMENT = "Overdue Fine Paid";

    private DashboardStatisticsService() {
    }

    public static long getTotalUsers() {
        return UserRepository.getInstance()
                .getAllUsers()
                .stream()
                .count();
    }

    public static long getTotalItems() {
        return ItemRepository.getInstance()
                .getAllItems()
                .stream()
                .count();
    }

    public static double getFineRevenue() {
        return getFineTransactions()
                .mapToDouble(transaction -> transaction.getAmount())
                .sum();
    }

    public static List<Item> getMostBorrowedItems() {
        return ItemRepository.getInstance()
                .getAllItems()
                .stream()
                .sorted(Comparator.comparingInt(
                        (Item item) -> item.getTotalBorrows())
                        .reversed())
                .limit(10)
                .toList();
    }

    public static Map<YearMonth, Double> getMonthlyFineRevenue() {
        return getFineTransactions()
                .collect(Collectors.groupingBy(
                        transaction -> YearMonth.from(
                                transaction.getTimeDate()
                        ),
                        () -> new TreeMap<>(),
                        Collectors.summingDouble(
                                transaction -> transaction.getAmount()
                        )
                ));
    }

    public static long getTotalBorrows() {
        return ItemRepository.getInstance()
                .getAllItems()
                .stream()
                .mapToLong(item -> item.getTotalBorrows())
                .sum();
    }

    public static long getActiveLoans() {
        return UserRepository.getInstance()
                .getRegularUsers()
                .stream()
                .flatMap(user -> user.getBorrowedItemIds().stream())
                .count();
    }

    public static long getFinePaymentCount() {
        return getFineTransactions().count();
    }

    public static long getBorrowedItemCount(RegularUser user) {
        return user.getBorrowedItems()
                .keySet()
                .stream()
                .count();
    }

    public static long getActiveReservationCount(RegularUser user) {
        return ReservationRepository.getInstance()
                .getActiveReservations()
                .stream()
                .filter(reservation ->
                        reservation.getUserId().equals(user.getId()))
                .filter(reservation -> reservation.isActive())
                .filter(reservation -> !reservation.isExpired())
                .count();
    }

    public static double getCurrentDebt(RegularUser user) {
        return user.getBorrowedItems()
                .keySet()
                .stream()
                .mapToDouble(item -> user.calculateFineForItem(item))
                .sum();
    }

    public static List<Transaction> getRecentTransactions(
            RegularUser user
    ) {
        return user.getWallet()
                .getTransactions()
                .stream()
                .sorted(Comparator.comparing(
                        (Transaction transaction) ->
                                transaction.getTimeDate())
                        .reversed())
                .limit(5)
                .toList();
    }

    private static Stream<Transaction> getFineTransactions() {
        return UserRepository.getInstance()
                .getRegularUsers()
                .stream()
                .map(user -> user.getWallet())
                .flatMap(wallet -> wallet.getTransactions().stream())
                .filter(transaction ->
                        transaction.getType() == TransactionType.DEDUCTION)
                .filter(transaction -> FINE_PAYMENT.equals(
                        transaction.getShortMessage()
                ));
    }
}
