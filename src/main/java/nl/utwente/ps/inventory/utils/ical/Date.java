package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

/**
 * ICal date used for DTSTART/DTEND with an RFC 5545 compliant object generator
 */
@Getter
@Setter
@AllArgsConstructor
public class Date implements ICalObject {

    @NonNull
    private Long timestamp;

    @NonNull
    private DateFormat dateFormat;

    @Override
    public String generate() {
        return dateFormat.generate(timestamp);
    }
}
