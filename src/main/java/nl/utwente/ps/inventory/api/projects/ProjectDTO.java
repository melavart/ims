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
@EqualsAndHashCode
public class ProjectDTO {
    private Integer id;
    @NotBlank(message = "Name of project must not be empty")
    private String name;
    private Long startDate;
    private Long endDate;
    @NotNull
    @Valid
    private UserDTO contactPerson;
}
