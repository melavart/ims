package nl.utwente.ps.inventory.utils.ical;

public interface ICalObject {

    /**
     * Generate a valid RFC 5545 ICalendar representation of the ICal object
     *
     * @return the ICalendar object as string
     */
    String generate();

}
