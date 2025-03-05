package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;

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
    @Column(name = "status", nullable = false)
    private Integer status;
    @Column(name = "response_date")
    private Integer responseDate;

    public Supervisor() {
    }

    public Supervisor(SupervisorId id, User user, User supervisor, Integer status, Integer responseDate) {
        this.id = id;
        this.user = user;
        this.supervisor = supervisor;
        this.status = status;
        this.responseDate = responseDate;
    }

    public SupervisorId getId() {
        return id;
    }

    public void setId(SupervisorId id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(User supervisor) {
        this.supervisor = supervisor;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(Integer responseDate) {
        this.responseDate = responseDate;
    }

}