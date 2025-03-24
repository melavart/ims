package nl.utwente.ps.inventory.api.supervisor;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.SupervisorId;
import nl.utwente.ps.inventory.database.User;

@Getter
@Setter
@AllArgsConstructor
public class SupervisorDTO {

    private SupervisorId supervisorId;

    private User user;

    private User supervisor;

    private ResponseStatus status;

    private Integer responseDate;
}
