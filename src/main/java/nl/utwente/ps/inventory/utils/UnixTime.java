package nl.utwente.ps.inventory.utils;

import java.util.Date;

/**
 * Class which can generate Unix timestamps by date
 */
public class UnixTime {

    private UnixTime(){}

    /**
     * Get the current Unix timestamp
     * @return the unix timestamp
     */
    public static Long getCurrentTime() {
        Date date = new Date();
        return getFromDate(date);
    }

    /**
     * Get the Unix timestamp from the provided date
     * @param date the date to get the unix timestamp from
     * @return the unix timestamp
     */
    public static Long getFromDate(Date date) {
        return date.getTime() / 1000;
    }

    /**
     * Convert a unix timestamp to a Date
     * @param currentTime the unix timestamp
     * @return the date
     */
    public static Date toDate(Long currentTime) {
        return new Date(currentTime * 1000);
    }
}
