package nl.utwente.ps.inventory.api.supervisor;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.utwente.ps.inventory.database.ResponseStatus;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupervisorDTO {

    private Integer guestId;

    private Integer employeeId;

    private ResponseStatus status;

    private Long requestDate;

    private Long responseDate;
}
