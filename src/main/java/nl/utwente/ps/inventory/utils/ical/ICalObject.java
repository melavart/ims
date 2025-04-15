package nl.utwente.ps.inventory.utils.ical;

public interface ICalObject {

    /**
     * Generate a valid ICalendar representation of the object
     * @return the ICalendar object as string
     */
    String generate();

}
