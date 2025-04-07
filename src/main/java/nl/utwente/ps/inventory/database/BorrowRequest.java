package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import lombok.*;

@Setter
@Getter
@Entity
@EqualsAndHashCode
@Table(name = "BorrowRequest")
@AllArgsConstructor
@NoArgsConstructor
public class BorrowRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User guest; // TODO rename the column in the DB to 'guest_id'

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private User employee; // TODO rename the column in the DB to 'employee_id'

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "status", nullable = false)
    private ResponseStatus status;

    @Column(name = "request_date", nullable = false)
    private Long requestDate;

    @Column(name = "response_date")
    private Long responseDate;

}