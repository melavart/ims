package nl.utwente.ps.inventory.api.borrow;

import lombok.*;
import nl.utwente.ps.inventory.database.ResponseStatus;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BorrowRequestDTO {

    private Integer id;
    private Integer userId;
    private Integer supervisorId;
    private ResponseStatus status;
    private Long requestDate;
    private Long responseDate;
}