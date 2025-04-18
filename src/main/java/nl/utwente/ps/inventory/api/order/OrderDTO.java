package nl.utwente.ps.inventory.api.order;

import jakarta.validation.constraints.Min;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@EqualsAndHashCode
public class OrderDTO {

    private Integer id;

    private Integer userId;

    private Integer projectId;

    @NonNull
    private Integer collectionId;

    @NonNull
    @Min(1)
    private Integer quantity;

    private Long orderDate;


}
