package nl.utwente.ps.inventory.api.supervisor;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.SupervisorId;
import nl.utwente.ps.inventory.database.User;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupervisorDTO {

    private Integer userId;

    private Integer supervisorId;

    private ResponseStatus status;

    private Integer responseDate;
}
