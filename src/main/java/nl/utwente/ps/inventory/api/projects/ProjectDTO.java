package nl.utwente.ps.inventory.api.projects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import nl.utwente.ps.inventory.api.user.UserDTO;


@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProjectDTO extends BaseProjectDTO {
    @NotNull
    @Valid
    private UserDTO contactPerson;

    public ProjectDTO(Integer id, String name, Long start, Long end, UserDTO contactPerson) {
        super(id, name, start, end);
        this.contactPerson = contactPerson;
    }
}
