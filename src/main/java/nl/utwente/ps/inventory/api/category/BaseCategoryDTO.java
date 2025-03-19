package nl.utwente.ps.inventory.api.category;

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

    @NonNull
    private String name;

}
