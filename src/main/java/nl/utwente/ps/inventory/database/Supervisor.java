package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import lombok.*;

@Setter
@Getter
@EqualsAndHashCode
@Entity
@Table(name = "Supervisor")
@AllArgsConstructor
@NoArgsConstructor
public class Supervisor {
    @EmbeddedId
    private SupervisorId id;
    @MapsId("guestId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "guest_id", nullable = false)
    private User guest;
    @MapsId("employeeId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "status", nullable = false)
    private ResponseStatus status;
    @Column(name = "request_date", nullable = false)
    private Long requestDate;
    @Column(name = "response_date")
    private Long responseDate;


    /**
     * @deprecated Use getGuest() instead
     */
    public User getUser() {
        return guest;
    }

    /**
     * @deprecated Use getEmployee() instead
     */
    public User getSupervisor() {
        return employee;
    }

}