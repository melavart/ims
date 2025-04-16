package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nl.utwente.ps.inventory.utils.UnixTime;

@Getter
@AllArgsConstructor
public enum DateFormat {

    DATETIME("yyyyMMdd'T'HHmmss'Z'", ":"),
    DATE("yyyyMMdd", ";VALUE=DATE:")
    ;


    private final String format;

    /** Prefix which comes after DTSTART/DTEND and before the formatted time **/
    private final String prefix;

    public String generate(Long timestamp) {
        return prefix + formatTimestamp(timestamp);
    }

    public String formatTimestamp(Long timestamp) {
        return UnixTime.formatTimestamp(timestamp, format);
    }
}
