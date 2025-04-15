package nl.utwente.ps.inventory.api.borrow;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nonnull;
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
    @Nonnull
    private Integer guestId;
    @Nonnull
    private Integer employeeId;
    private ResponseStatus status;
    private Long requestDate;
    private Long responseDate;
}