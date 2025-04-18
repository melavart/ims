package nl.utwente.ps.inventory.api.supervisor;

import lombok.*;
import nl.utwente.ps.inventory.database.ResponseStatus;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class SupervisorDTO {

    private Integer guestId;

    private Integer employeeId;

    private ResponseStatus status;

    private Long requestDate;

    private Long responseDate;
}
