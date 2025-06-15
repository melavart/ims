package nl.utwente.ps.inventory.utils.ical;

import nl.utwente.ps.inventory.utils.UnixTime;

/**
 * Event which takes place the full day in which the timestamp is located
 */
public class DayEvent extends Event {

    public DayEvent(String uid, String name, String description, Long timestamp, boolean cancelled) {
        super(
                uid,
                name,
                description,
                createDate(timestamp),
                createDate(timestamp + UnixTime.DAY),
                cancelled
        );
    }

    private static Date createDate(Long timestamp) {
        return new Date(timestamp, DateFormat.DATE);
    }

}
