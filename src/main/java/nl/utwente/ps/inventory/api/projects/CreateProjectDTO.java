package nl.utwente.ps.inventory.api.projects;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CreateProjectDTO extends BaseProjectDTO {
    @NotNull
    @Valid
    private Integer contactPersonId;

    public CreateProjectDTO(Integer id, String name, Long startDate, Long endDate, Integer contactPersonId) {
        super(id, name, startDate, endDate);
        this.contactPersonId = contactPersonId;
    }
}
