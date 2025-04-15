package nl.utwente.ps.inventory.utils.ical;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;


public final class ICalGenerator {

    public static Event createEventFromBorrowItem(BorrowItemDTO borrowItem) {
        String uid = borrowItem.getIdentifier();
        String name = "Return " + borrowItem.getItemName();
        Long timestamp = borrowItem.getBorrowedUntil();

        return new DayEvent(uid, name, timestamp);
    }

}
