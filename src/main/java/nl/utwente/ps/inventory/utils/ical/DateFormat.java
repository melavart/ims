package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nl.utwente.ps.inventory.utils.UnixTime;

/**
 * Enum containing the different date formats ICal supports for DTSTART and DTEND
 * including the time format and unique prefix
 */
@Getter
@AllArgsConstructor
public enum DateFormat {

    DATETIME("yyyyMMdd'T'HHmmss'Z'", ":"),
    DATE("yyyyMMdd", ";VALUE=DATE:");


    private final String format;

    /**
     * Prefix which comes after DTSTART/DTEND and before the formatted time
     **/
    private final String prefix;

    /**
     * Generate the timestamp to be used in a ICal Event body
     *
     * @param timestamp the timestamp to format
     * @return the generated ICal content
     */
    public String generate(Long timestamp) {
        return prefix + formatTimestamp(timestamp);
    }

    /**
     * Format the given timestamp with the date format
     *
     * @param timestamp the UNIX timestamp to format
     * @return the formatted timestamp
     */
    public String formatTimestamp(Long timestamp) {
        return UnixTime.formatTimestamp(timestamp, format);
    }
}
