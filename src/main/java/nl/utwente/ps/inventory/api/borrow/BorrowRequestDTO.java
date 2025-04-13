package nl.utwente.ps.inventory.api.borrow;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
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

    /**
     * Helper function to make sure the frontend does not break
     * TODO should be removed when this is changed in the front end
     * @return the guest id
     */
    @JsonProperty("userId")
    public Integer getGuestId() {
        return guestId;
    }

    /**
     * Helper function to make sure the frontend does not break
     * TODO should be removed when this is changed in the front end
     */
    @JsonProperty("userId")
    public void setGuestId(Integer guestId) {
        this.guestId = guestId;
    }

    /**
     * Helper function to make sure the frontend does not break
     * TODO should be removed when this is changed in the front end
     * @return the employee id
     */
    @JsonProperty("supervisorId")
    public Integer getEmployeeId() {
        return employeeId;
    }

    /**
     * Helper function to make sure the frontend does not break
     * TODO should be removed when this is changed in the front end
     */
    @JsonProperty("supervisorId")
    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }
}