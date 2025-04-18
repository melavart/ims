package nl.utwente.ps.inventory.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Class which can generate Unix timestamps by date
 */
public class UnixTime {

    /**
     * Day in seconds
     */
    public static final Long DAY = 24 * 60 * 60L;

    public static final int DAYS_IN_MONTH = 31;

    public static final Long MONTH = DAYS_IN_MONTH * DAY;

    private UnixTime() {
    }

    /**
     * Get the current Unix timestamp
     *
     * @return the unix timestamp
     */
    public static Long getCurrentTime() {
        Date date = new Date();
        return getFromDate(date);
    }

    /**
     * Get the Unix timestamp from the provided date
     *
     * @param date the date to get the unix timestamp from
     * @return the unix timestamp
     */
    public static Long getFromDate(Date date) {
        return date.getTime() / 1000;
    }

    /**
     * Convert a unix timestamp to a Date
     *
     * @param currentTime the unix timestamp
     * @return the date
     */
    public static Date toDate(Long currentTime) {
        return new Date(currentTime * 1000);
    }

    /**
     * Format a UNIX timestamp to a string with the given pattern
     *
     * @param timestamp the UNIX timestamp
     * @param pattern   a SimpleDateFormat pattern
     * @return the formatted date
     */
    public static String formatTimestamp(Long timestamp, String pattern) {
        Date date = toDate(timestamp);

        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        return formatter.format(date);
    }

    /**
     * Get the date from the unix timestamp
     *
     * @param timestamp the unix timestamp
     * @return the timestamp formatted as 'dd-MM-yyyy'
     */
    public static String getFormattedDate(Long timestamp) {
        return formatTimestamp(timestamp, "dd-MM-yyyy");
    }

    /**
     * Get the date and time from the unix timestamp
     *
     * @param timestamp the unix timestamp
     * @return the timestamp formatted as 'dd-MM-yyyy HH:mm'
     */
    private String getFormattedDateTime(Long timestamp) {
        return formatTimestamp(timestamp, "dd-MM-yyyy HH:mm");
    }
}
