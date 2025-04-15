package nl.utwente.ps.inventory.utils.ical;

import nl.utwente.ps.inventory.utils.UnixTime;

/**
 * Event which takes place the full day in which the timestamp is located
 */
public class DayEvent extends Event {

    public DayEvent(String uid, String name, Long timestamp) {
        Date start = new Date(timestamp, DateFormat.DATE);
        Date end = new Date(timestamp + UnixTime.DAY, DateFormat.DATE);
        super(uid, name, start, end);
    }

}
