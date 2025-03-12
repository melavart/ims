package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;

@Entity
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
    private Integer requestDate;

    @Column(name = "response_date")
    private Integer responseDate;

    public BorrowRequest() {
    }

    public BorrowRequest(Integer id, User user, User supervisor, ResponseStatus status, Integer requestDate, Integer responseDate) {
        this.id = id;
        this.user = user;
        this.supervisor = supervisor;
        this.status = status;
        this.requestDate = requestDate;
        this.responseDate = responseDate;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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

    public ResponseStatus getStatus() {
        return status;
    }

    public void setStatus(ResponseStatus status) {
        this.status = status;
    }

    public Integer getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Integer requestDate) {
        this.requestDate = requestDate;
    }

    public Integer getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(Integer responseDate) {
        this.responseDate = responseDate;
    }

}