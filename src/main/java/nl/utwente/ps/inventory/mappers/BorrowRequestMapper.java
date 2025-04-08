package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.borrow.BorrowRequestDTO;
import nl.utwente.ps.inventory.database.BorrowRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface BorrowRequestMapper {

    @Mapping(target = "guestId", source = "guest.id")
    @Mapping(target = "employeeId", source = "employee.id")
    BorrowRequestDTO borrowRequestToBorrowRequestDTO(BorrowRequest borrowRequest);

    @Mapping(target = "guest.id", source = "guestId")
    @Mapping(target = "employee.id", source = "employeeId")
    BorrowRequest borrowRequestDTOToBorrowRequest(BorrowRequestDTO borrowRequestDTO);

    List<BorrowRequestDTO> borrowRequestToDTOSet(List<BorrowRequest> borrowRequests);

    List<BorrowRequest> borrowRequestToEntitySet(List<BorrowRequestDTO> borrowRequestDTOs);
}