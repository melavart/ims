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
    List<Event> events;


    @Override
    public final String generate() {
        if (events.isEmpty()) {
            throw new InvalidICalException("Event list cannot be empty");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCALENDAR\n");
        sb.append("VERSION:2.0\n");
        sb.append("CALSCALE:GREGORIAN\n");

        for (Event event : events) {
            sb.append(event.generate());
        }

        sb.append("END:VCALENDAR\n");
        return sb.toString();
    }
}
