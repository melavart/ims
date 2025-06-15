package nl.utwente.ps.inventory.utils.ical;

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
    public static final String CALENDAR_NAME = "PS Inventory System";
    public static final String EVENT_NAME_PREFIX = "[PS Inventory System] ";
    public static final String EVENT_UID_SUFFIX = "@ps-inventory-system.utwente.nl";
    public static final String NEW_LINE = "\\n";

    private ICalGenerator() {
    }


    /**
     * Generate an identifier which contains all data that should match all borrow details that cannot be changed
     *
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
     *
     * @param name       name for the event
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
     *
     * @param borrowedItems the items which should be included in the Calendar
     * @return the created calendar
     */
    public static Calendar createReturnReminderCalendar(List<BorrowItemDTO> borrowedItems) {

        List<Event> events = new ArrayList<>();

        for (BorrowItemDTO borrowedItem : borrowedItems) {

            String name = EVENT_NAME_PREFIX + "Return: ";


            events.add(createBorrowedUntilEvent(name, borrowedItem, false));
        }

        return new Calendar(PRODID, CALENDAR_NAME, events);
    }

    /**
     * Get the borrow item name to display in the ICal description
     *
     * @param borrowedItem the borrowed item to display
     * @return the name of the item
     */
    public static String getBorrowItemName(BorrowItemDTO borrowedItem) {
        StringBuilder name = new StringBuilder();
        if (borrowedItem.getQuantity() > 1) {
            name.append(borrowedItem.getQuantity()).append("x ");
        }
        name.append(borrowedItem.getItemName());
        name.append(" [").append(borrowedItem.getItemCollectionId()).append("]");
        if (borrowedItem.getItemId() != null) {
            name.append(", Item ID: ").append(borrowedItem.getItemId());
        }
        return name.toString();
    }

    /**
     * Generate return reminders for the given items
     *
     * @param itemsByDate the items mapped by their date
     * @param cancelled   if the events should be cancelled
     * @return the resulting events
     */
    public static List<Event> getReturnReminderEventsByBorrowItems(Map<String, List<BorrowItemDTO>> itemsByDate, boolean cancelled) {

        List<Event> events = new ArrayList<>();
        for (Map.Entry<String, List<BorrowItemDTO>> entry : itemsByDate.entrySet()) {
            BorrowItemDTO first = entry.getValue().getFirst();

            // 'unique' uid for the event
            String uid = getUID(entry.getKey(), first.getUserId());
            String name = EVENT_NAME_PREFIX;
            StringBuilder desc = new StringBuilder();

            if (!cancelled) {
                name += "Return Borrowed Items";

                // include all items that need to be returned
                desc.append("The following items need to be returned:");
                for (BorrowItemDTO borrowedItem : entry.getValue()) {
                    desc.append(NEW_LINE).append(" - ");
                    desc.append(getBorrowItemName(borrowedItem));
                }
            } else {
                name += "CANCELLED";
                desc.append("All items have been returned");
            }

            events.add(new DayEvent(uid, name, desc.toString(), first.getBorrowedUntil(), cancelled));
        }

        return events;
    }

    /**
     * Generate the UID that identifies a date for a specific user
     *
     * @param date   the date of the reminder
     * @param userId the user who borrowed the items
     * @return the event UID
     */
    public static String getUID(String date, Integer userId) {
        return date + "_" + userId + EVENT_UID_SUFFIX;
    }

    /**
     * Map all items by their return date
     *
     * @param items the items to map
     * @return a map containing the yyyyMMdd string and the items that have to be returned at that date
     */
    public static Map<String, List<BorrowItemDTO>> getItemsByDate(List<BorrowItemDTO> items) {
        Map<String, List<BorrowItemDTO>> itemsByDate = new HashMap<>();
        for (BorrowItemDTO item : items) {
            String date = DateFormat.DATE.formatTimestamp(item.getBorrowedUntil());
            itemsByDate.computeIfAbsent(date, _ -> new ArrayList<>()).add(item);
        }
        return itemsByDate;
    }

    /**
     * Generate a calendar containing all return dates for the borrowed items
     *
     * @param borrowed the items a user has borrowed
     * @return a calendar with events for all unique dates with the items that should be returned
     */
    public static Calendar getReturnReminderCalendar(List<BorrowItemDTO> borrowed) {

        Map<String, List<BorrowItemDTO>> borrowedByDate = getItemsByDate(borrowed);
        List<Event> events = getReturnReminderEventsByBorrowItems(borrowedByDate, false);

        return new Calendar(PRODID, CALENDAR_NAME, events);
    }

    /**
     * Generate a calendar containing all return dates for the borrowed items and cancelled events for returned items.
     *
     * @param borrowed the items a user has borrowed
     * @param returned the items a user has returned
     * @return a calendar with events for all unique dates with the items that should be returned
     */
    public static Calendar getReturnReminderCalendar(List<BorrowItemDTO> borrowed, List<BorrowItemDTO> returned) {

        Map<String, List<BorrowItemDTO>> borrowedByDate = getItemsByDate(borrowed);
        Map<String, List<BorrowItemDTO>> returnedByDate = getItemsByDate(returned);

        // get all dates that are in returnedByDate but not in itemsByDate
        List<String> cancelledDates = returnedByDate.keySet().stream().filter(d -> !borrowedByDate.containsKey(d)).toList();

        Map<String, List<BorrowItemDTO>> cancelledByDate = new HashMap<>();
        for (String date : cancelledDates) {
            cancelledByDate.put(date, returnedByDate.get(date));
        }

        // get all cancelled and non-cancelled events
        List<Event> events = getReturnReminderEventsByBorrowItems(borrowedByDate, false);
        events.addAll(getReturnReminderEventsByBorrowItems(cancelledByDate, true));

        return new Calendar(PRODID, CALENDAR_NAME, events);
    }
}
