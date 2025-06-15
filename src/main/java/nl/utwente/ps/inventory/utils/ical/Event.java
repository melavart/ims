package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import nl.utwente.ps.inventory.utils.UnixTime;

/**
 * ICal Calendar Event with an RFC 5545 compliant object generator
 */
@Getter
@Setter
@AllArgsConstructor
public class Event implements ICalObject {

    @NonNull
    private String uid;
    @NonNull
    private String name;
    private String description;
    @NonNull
    private Date start;
    @NonNull
    private Date end;
    private boolean cancelled;

    /**
     * Generate an ICal event
     *
     * @return the ICal event as string
     */
    public final String generate() {
        // format the current time as DateTime
        Long now = UnixTime.getCurrentTime();
        String dtStamp = DateFormat.DATETIME.formatTimestamp(now);

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VEVENT\r\n");
        sb.append("UID:").append(uid).append("\r\n");
        sb.append("DTSTAMP:").append(dtStamp).append("\r\n");
        sb.append("DTSTART").append(start.generate()).append("\r\n");
        sb.append("DTEND").append(end.generate()).append("\r\n");
        sb.append("SEQUENCE:").append(now).append("\r\n"); // sequence as unix time for simplicity
        sb.append("SUMMARY:").append(name).append("\r\n");
        if (description != null) sb.append("DESCRIPTION:").append(description).append("\r\n");

        sb.append("STATUS:").append(cancelled ? "CANCELLED" : "CONFIRMED").append("\r\n");
        sb.append("END:VEVENT\r\n");
        return sb.toString();
    }
}
