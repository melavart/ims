package nl.utwente.ps.inventory.api.category;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@EqualsAndHashCode
public class BaseCategoryDTO {

    private Integer id;

    @NonNull
    private String name;

}
