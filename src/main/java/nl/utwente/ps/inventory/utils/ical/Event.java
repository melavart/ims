package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.utils.UnixTime;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class Event implements ICalObject {

    @NonNull
    private String uid;
    @NonNull
    private String name;
    @NonNull
    private Date start;
    @NonNull
    private Date end;

    /**
     * Create a new Event with a random UUID as event UID
     */
    public Event(@NonNull String name, @NonNull Date start, @NonNull Date end) {
        // generate random uuid
        this.uid = UUID.randomUUID().toString();
        this.name = name;
        this.start = start;
        this.end = end;
    }


    /**
     * Generate an ICal event
     * @return the ICal event as string
     */
    public final String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VEVENT\n");
        sb.append("UID:").append(uid).append("\n");
        sb.append("SUMMARY:").append(name).append("\n");
        sb.append("DTSTART").append(start.generate()).append("\n");
        sb.append("DTEND").append(end.generate()).append("\n");
        sb.append("END:VEVENT\n");
        return sb.toString();
    }
}
