/**
 * Convert a UNIX timestamp into a date string.
 * @param date UNIX timestamp of the data
 * @returns {string} Date string
 */
function UnixToString(date) {
    const obj = UnixToDate(date);

    if (obj == null) {
        return "N/A";
    }

    return obj.toDateString();
}

/**
 * Convert a UNIX timestamp into a date.
 * @param date UNIX timestamp of the data
 * @returns {Date|null} Date or null
 * @constructor
 */
function UnixToDate(date) {
    if (typeof (date) !== "number") {
        console.error("Given date must be a number!");
        return null;
    }

    return new Date(date * 1000);
}

/**
 * Convert a date into a UNIX timestamp.
 * @param date Date to convert
 * @returns {number} UNIX timestamp
 * @constructor
 */
function DateToUnix(date) {
    return Math.floor(date / 1000);
}

/**
 * Convert a string date to a UNIX timestamp.
 * @param date string representation of date
 * @returns {number} UNIX timestamp
 * @constructor
 */
function StringDateToUnix(date) {
    const createdDate = new Date(date);
    if (Number.isNaN(createdDate.valueOf())) {
        return null;
    }

    return DateToUnix(createdDate);
}

export {UnixToString, UnixToDate, DateToUnix, StringDateToUnix};