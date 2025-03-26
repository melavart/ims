package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@Entity
@EqualsAndHashCode
@Table(name = "BorrowRequest")
public class BorrowRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private User supervisor;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "status", nullable = false)
    private ResponseStatus status;

    @Column(name = "request_date", nullable = false)
    private LocalDate requestDate;

    @Column(name = "response_date")
    private LocalDate responseDate;

    public BorrowRequest() {
    }

    public BorrowRequest(Integer id, User user, User supervisor, ResponseStatus status, LocalDate requestDate, LocalDate responseDate) {
        this.id = id;
        this.user = user;
        this.supervisor = supervisor;
        this.status = status;
        this.requestDate = requestDate;
        this.responseDate = responseDate;
    }
}