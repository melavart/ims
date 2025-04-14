package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.borrow.BorrowRequestDTO;
import nl.utwente.ps.inventory.database.BorrowRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BorrowRequestMapper {

    @Mapping(target = "guestId", source = "guest.id")
    @Mapping(target = "employeeId", source = "employee.id")
    BorrowRequestDTO toDTO(BorrowRequest borrowRequest);

    @Mapping(target = "guest.id", source = "guestId")
    @Mapping(target = "employee.id", source = "employeeId")
    BorrowRequest toEntity(BorrowRequestDTO borrowRequestDTO);

    List<BorrowRequestDTO> toDTOList(List<BorrowRequest> borrowRequests);

    List<BorrowRequest> toEntityList(List<BorrowRequestDTO> borrowRequestDTOs);
}