package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.util.List;

/**
 * ICal calendar object with an RFC 5545 compliant object generator
 */
@Getter
@Setter
@AllArgsConstructor
public class Calendar implements ICalObject {

    public static final int MAX_LINE_LENGTH = 75;
    public static final String FOLD = "\r\n ";

    @NonNull
    String prodId;
    @NonNull
    String name;
    @NonNull
    List<Event> events;

    /**
     * Fold the content such that all lines match the max line length of ICalendar
     *
     * @param content the content to fold
     * @return the folded content
     */
    public static String foldContentLines(String content) {

        StringBuilder sb = new StringBuilder();
        String[] lines = content.split("\r\n");

        for (String line : lines) {
            // fold the line
            while (line.length() >= MAX_LINE_LENGTH) {
                sb.append(line, 0, MAX_LINE_LENGTH).append(FOLD);
                line = line.substring(MAX_LINE_LENGTH);
            }
            sb.append(line).append("\r\n");
        }

        return sb.toString();
    }

    @Override
    public final String generate() {
        if (events.isEmpty()) {
            throw new ICalException("Event list cannot be empty");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCALENDAR\r\n");
        sb.append("VERSION:2.0\r\n");
        sb.append("PRODID:").append(prodId).append("\r\n");
        sb.append("CALSCALE:GREGORIAN\r\n");
        sb.append("X-WR-CALNAME:").append(name).append("\r\n");
        sb.append("METHOD:REQUEST\r\n");

        for (Event event : events) {
            sb.append(event.generate());
        }

        sb.append("END:VCALENDAR\r\n");
        return foldContentLines(sb.toString());
    }
}
