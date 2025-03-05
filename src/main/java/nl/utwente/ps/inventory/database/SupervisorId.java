package nl.utwente.ps.inventory.database;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.Hibernate;

import java.util.Objects;

@Embeddable
public class SupervisorId implements java.io.Serializable {
    private static final long serialVersionUID = -1507321384566701286L;
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "supervisor_id", nullable = false)
    private Integer supervisorId;

    public SupervisorId() {
    }

    public SupervisorId(Integer userId, Integer supervisorId) {
        this.userId = userId;
        this.supervisorId = supervisorId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Integer supervisorId) {
        this.supervisorId = supervisorId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        SupervisorId entity = (SupervisorId) o;
        return Objects.equals(this.supervisorId, entity.supervisorId) &&
                Objects.equals(this.userId, entity.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supervisorId, userId);
    }

}