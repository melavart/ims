package nl.utwente.ps.inventory.api.projects;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public abstract class BaseProjectDTO {
    private Integer id;
    @NotBlank(message = "Name of project must not be empty")
    private String name;
    private Long startDate;
    private Long endDate;

}