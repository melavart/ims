package nl.utwente.ps.inventory.api.category;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@EqualsAndHashCode
@ToString
public class BaseCategoryDTO {

    private Integer id;

    @NotBlank
    private String name;

}
