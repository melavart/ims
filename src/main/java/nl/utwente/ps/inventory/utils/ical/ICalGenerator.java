package nl.utwente.ps.inventory.utils.ical;

import lombok.Getter;
import lombok.NonNull;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Class to easily generate some ICal objects
 */
public final class ICalGenerator {

    public static final String PRODID = "-//utwente/ps/INVENTORY v1.0//EN";
    public static final String EVENT_NAME_PREFIX = "[PS Inventory System] ";
    public static final String EVENT_UID_SUFFIX = "@ps-inventory-system.utwente.nl";
    public static final String NEW_LINE = "\\n";

    private ICalGenerator() {}


    /**
     * Generate an identifier which contains all data that should match all borrow details that cannot be changed
     * @return a string containing the identifier
     */
    public static String getBorrowItemUID(@NonNull BorrowItemDTO borrowItem) {

        // list of objects to include in the UID to uniquely identify some dto
        // these objects will never change in the lifetime of the borrow item

        return borrowItem.getId() + ";" +
                borrowItem.getUserId() + ";" +
                borrowItem.getItemCollectionId() + ";" +
                borrowItem.getItemId() + ";" +
                borrowItem.getRequestId() + ";" +
                borrowItem.getQuantity() + ";" +
                borrowItem.getBorrowDate() + ";";
    }

    /**
     * Create a new ICal event for the day the borrow item should be returned
     * @param name name for the event
     * @param borrowItem the borrow item for which the event should be created
     * @return the created ICal event
     */
    public static Event createBorrowedUntilEvent(String name, BorrowItemDTO borrowItem, boolean cancelled) {
        String uid = getBorrowItemUID(borrowItem);
        Long timestamp = borrowItem.getBorrowedUntil();

        return new DayEvent(uid, name, null, timestamp, cancelled);
    }

    /**
     * Create a new ICal Calendar containing reminders for all the given borrowed items
     * @param borrowedItems the items which should be included in the Calendar
     * @return the created calendar
     */
    public static Calendar createReturnReminderCalendar(List<BorrowItemDTO> borrowedItems) {

        List<Event> events = new ArrayList<>();

        for (BorrowItemDTO borrowedItem : borrowedItems) {
            System.out.println(borrowedItem);

            String name = EVENT_NAME_PREFIX + "Return: ";


            events.add(createBorrowedUntilEvent(name, borrowedItem, false));
        }

        return new Calendar(PRODID, events);
    }

    public static String getBorrowItemName(BorrowItemDTO borrowedItem) {
        StringBuilder name = new StringBuilder();
        if (borrowedItem.getQuantity() > 1) {
            name.append(borrowedItem.getQuantity()).append("x ");
        }
        name.append(borrowedItem.getItemName());
        name.append(" [").append(borrowedItem.getItemCollectionId()).append("] ");
        if (borrowedItem.getItemId() != null) {
            name.append(", Item ID: ").append(borrowedItem.getItemId());
        }
        return name.toString();
    }

    public static Calendar createReturnReminderCalendarByDate(List<BorrowItemDTO> borrowItems) {

        // map all items to their return dates, can be the same date
        Map<String, List<BorrowItemDTO>> itemsByDate = new HashMap<>();
        for (BorrowItemDTO borrowedItem : borrowItems) {
            String date = DateFormat.DATE.formatTimestamp(borrowedItem.getBorrowedUntil());
            itemsByDate.computeIfAbsent(date, k -> new ArrayList<>()).add(borrowedItem);
        }

        List<Event> events = new ArrayList<>();
        for (Map.Entry<String, List<BorrowItemDTO>> entry : itemsByDate.entrySet()) {
            BorrowItemDTO first = entry.getValue().getFirst();

            // 'unique' uid for the event
            String uid = entry.getKey() + "_" + first.getUserId() + EVENT_UID_SUFFIX;

            String name = EVENT_NAME_PREFIX + "Return Borrowed Items";

            StringBuilder desc = new StringBuilder();
            desc.append("The following items need to be returned:").append(NEW_LINE);
            for (BorrowItemDTO borrowedItem : entry.getValue()) {
                desc.append(NEW_LINE).append(" - ");
                desc.append(getBorrowItemName(borrowedItem));
            }

            events.add(new DayEvent(uid, name, desc.toString(), first.getBorrowedUntil(), false));
        }

        return new Calendar(PRODID, events);
    }
}
