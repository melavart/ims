package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;

@Entity
public class ItemDamage {
    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrow_id", nullable = false)
    private BorrowItem borrow;

    @Lob
    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "state", nullable = false)
    private Integer state;

    @Column(name = "reported_date", nullable = false)
    private Integer reportedDate;

    @Column(name = "quantity")
    private Integer quantity;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public BorrowItem getBorrow() {
        return borrow;
    }

    public void setBorrow(BorrowItem borrow) {
        this.borrow = borrow;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public Integer getReportedDate() {
        return reportedDate;
    }

    public void setReportedDate(Integer reportedDate) {
        this.reportedDate = reportedDate;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

}