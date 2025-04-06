package nl.utwente.ps.inventory.api.projects;

import lombok.*;
import nl.utwente.ps.inventory.api.user.UserDTO;


@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class ProjectDTO {
    private String name;
    private Long startDate;
    private Long endDate;
    private UserDTO contactPerson;
}
