package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class Calendar implements ICalObject {

    @NonNull
    String prodId;
    @NonNull
    String name;
    @NonNull
    List<Event> events;


    @Override
    public final String generate() {
        if (events.isEmpty()) {
            throw new ICalException("Event list cannot be empty");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCALENDAR\n");
        sb.append("VERSION:2.0\n");
        sb.append("PRODID:").append(prodId).append("\n");
        sb.append("CALSCALE:GREGORIAN\n");
        sb.append("X-WR-CALNAME:").append(name).append("\n");
        sb.append("METHOD:REQUEST\n");

        for (Event event : events) {
            sb.append(event.generate());
        }

        sb.append("END:VCALENDAR\n");
        return sb.toString();
    }
}
