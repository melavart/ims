/**
 * Convert a UNIX timestamp into a date string.
 * @param date UNIX timestamp of the data
 * @returns {string} Date string
 */
export function restructureDates(date) {
    if (typeof (date) !== "number") {
        return "N/A";
    }

    return new Date(date * 1000).toDateString();
}