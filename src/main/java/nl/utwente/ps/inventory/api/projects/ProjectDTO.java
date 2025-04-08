package nl.utwente.ps.inventory.api.projects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import nl.utwente.ps.inventory.api.user.UserDTO;


@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProjectDTO extends BaseProjectDTO{
    @NotNull
    @Valid
    private UserDTO contactPerson;
}
