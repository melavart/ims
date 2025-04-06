package nl.utwente.ps.inventory.api.category;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class BaseCategoryDTO {
    private Integer id;

    @NotBlank(message = "Name of category cannot be empty")
    private String name;

}
