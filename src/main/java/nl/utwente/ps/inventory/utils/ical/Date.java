package nl.utwente.ps.inventory.utils.ical;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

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
