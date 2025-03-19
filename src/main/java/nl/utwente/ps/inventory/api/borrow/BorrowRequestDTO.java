package nl.utwente.ps.inventory.api.borrow;

import lombok.*;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.User;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BorrowRequestDTO {

    private Integer id;
    private Integer userId;
    private Integer supervisorId;
    private ResponseStatus status;
    private Integer requestDate;
    private Integer responseDate;

//    public BorrowRequestDTO(Integer id, User user, User supervisor, ResponseStatus status, Integer requestDate, Integer responseDate) {
//    }
//
//    public BorrowRequestDTO(BorrowRequest borrowRequest) {
//        this.id = borrowRequest.getId();
//        this.userId = borrowRequest.getUser().getId();
//        this.supervisorId = borrowRequest.getSupervisor() != null ? borrowRequest.getSupervisor().getId() : null;
//        this.status = borrowRequest.getStatus();
//        this.requestDate = borrowRequest.getRequestDate();
//        this.responseDate = borrowRequest.getResponseDate();
//    }
//
//    public Integer getId() {
//        return id;
//    }
//
//    public void setId(Integer id) {
//        this.id = id;
//    }
//
//    public Integer getUserId() {
//        return userId;
//    }
//
//    public void setUserId(Integer userId) {
//        this.userId = userId;
//    }
//
//    public Integer getSupervisorId() {
//        return supervisorId;
//    }
//
//    public void setSupervisorId(Integer supervisorId) {
//        this.supervisorId = supervisorId;
//    }
//
//    public ResponseStatus getStatus() {
//        return status;
//    }
//
//    public void setStatus(ResponseStatus status) {
//        this.status = status;
//    }
//
//    public Integer getRequestDate() {
//        return requestDate;
//    }
//
//    public void setRequestDate(Integer requestDate) {
//        this.requestDate = requestDate;
//    }
//
//    public Integer getResponseDate() {
//        return responseDate;
//    }
//
//    public void setResponseDate(Integer responseDate) {
//        this.responseDate = responseDate;
//    }
//
//    public BorrowRequestDTO createBorrowRequest(User user, User supervisor) {
//        return new BorrowRequestDTO(id, user, supervisor, status, requestDate, responseDate);
//    }
}