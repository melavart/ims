package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@EqualsAndHashCode
@Entity
public class Supervisor {
    @EmbeddedId
    private SupervisorId id;
    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @MapsId("supervisorId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supervisor_id", nullable = false)
    private User supervisor;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "status", nullable = false)
    private ResponseStatus status;
    @Column(name = "response_date")
    private Integer responseDate;

    public Supervisor() {
    }

    public Supervisor(SupervisorId id, User user, User supervisor, ResponseStatus status, Integer responseDate) {
        this.id = id;
        this.user = user;
        this.supervisor = supervisor;
        this.status = status;
        this.responseDate = responseDate;
    }

}