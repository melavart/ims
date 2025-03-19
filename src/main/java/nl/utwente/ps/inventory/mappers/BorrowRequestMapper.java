package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.borrow.BorrowRequestDTO;
import nl.utwente.ps.inventory.database.BorrowRequest;
import org.mapstruct.Mapper;

import java.util.Set;

@Mapper(componentModel = "spring")
public interface BorrowRequestMapper {

    BorrowRequestDTO borrowRequestToBorrowRequestDTO(BorrowRequest borrowRequest);

    BorrowRequest borrowRequestDTOToBorrowRequest(BorrowRequestDTO borrowRequestDTO);

    Set<BorrowRequestDTO> borrowRequestToDTOSet(Set<BorrowRequest> borrowRequests);

    Set<BorrowRequest> borrowRequestToEntitySet(Set<BorrowRequestDTO> borrowRequestDTOs);
}