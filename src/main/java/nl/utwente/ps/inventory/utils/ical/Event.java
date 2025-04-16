package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import nl.utwente.ps.inventory.utils.UnixTime;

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
    boolean cancelled;

    /**
     * Generate an ICal event
     * @return the ICal event as string
     */
    public final String generate() {
        // format the current time as DateTime
        Long now = UnixTime.getCurrentTime();
        String dtStamp = DateFormat.DATETIME.formatTimestamp(now);

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VEVENT\n");
        sb.append("UID:").append(uid).append("\n");
        sb.append("METHOD:REQUEST\n");
        sb.append("DTSTAMP:").append(dtStamp).append("\n");
        sb.append("DTSTART").append(start.generate()).append("\n");
        sb.append("DTEND").append(end.generate()).append("\n");
        sb.append("SEQUENCE:").append(now).append("\n"); // sequence as unix time for simplicity
        sb.append("SUMMARY:").append(name).append("\n");
        if (description != null) sb.append("DESCRIPTION:").append(description).append("\n");

        sb.append("STATUS:").append(cancelled ? "CANCELLED" : "CONFIRMED").append("\n");
        sb.append("END:VEVENT\n");
        return sb.toString();
    }
}
