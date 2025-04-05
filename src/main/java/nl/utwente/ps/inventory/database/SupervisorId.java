package nl.utwente.ps.inventory.database;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.util.Objects;

@Setter
@Getter
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class SupervisorId implements java.io.Serializable {
    private static final long serialVersionUID = -1507321384566701286L;
    @Column(name = "guest_id", nullable = false)
    private Integer guestId;

    @Column(name = "employee_id", nullable = false)
    private Integer employeeId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        SupervisorId entity = (SupervisorId) o;
        return Objects.equals(this.employeeId, entity.employeeId) &&
                Objects.equals(this.guestId, entity.guestId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId, guestId);
    }

}