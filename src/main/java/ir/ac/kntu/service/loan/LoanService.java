package ir.ac.kntu.service.loan;

import ir.ac.kntu.exception.AccessDeniedException;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.exception.ReservationLimitExceededException;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.ReservationRepository;
import ir.ac.kntu.service.items.ItemService;

public class LoanService {

    public static void loanItem(RegularUser user, String itemId) {
        validateBorrowLimit(user);
        Item item = findAvailableItem(itemId);
        validateNotBorrowed(user, itemId);
        validateReservationPriority(user, itemId);

        user.addBorrowedItemId(itemId);
        item.reduceCopiesAvailable(1);
        item.addTotalBorrows(1);
        ReservationRepository.getInstance()
                .completeReservation(itemId, user.getId());
    }

    private static void validateBorrowLimit(RegularUser user) {
        if (!user.canBorrowMore()) {
            throw new ReservationLimitExceededException(
                    "Maximum borrow limit reached."
            );
        }
    }

    private static Item findAvailableItem(String itemId) {
        Item item = ItemService.findItemById(itemId);
        if (item == null || !item.isAvailable()) {
            throw new DataNotFoundException(
                    "Item with ID " + itemId
                            + " not found or unavailable."
            );
        }
        return item;
    }

    private static void validateNotBorrowed(
            RegularUser user, String itemId
    ) {
        if (user.getBorrowedItemIds().contains(itemId)) {
            throw new InvalidInputException(
                    "This item has been borrowed before"
            );
        }
    }

    private static void validateReservationPriority(
            RegularUser user, String itemId
    ) {
        boolean canBorrow = ReservationRepository.getInstance()
                .canUserBorrow(itemId, user.getId());
        if (!canBorrow) {
            throw new AccessDeniedException(
                    "This item is reserved for another user."
            );
        }
    }
}
