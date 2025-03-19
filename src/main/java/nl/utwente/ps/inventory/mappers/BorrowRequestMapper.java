package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.borrow.BorrowRequestDTO;
import nl.utwente.ps.inventory.database.BorrowRequest;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface BorrowRequestMapper {

    BorrowRequestDTO borrowRequestToBorrowRequestDTO(BorrowRequest borrowRequest);

    BorrowRequest borrowRequestDTOToBorrowRequest(BorrowRequestDTO borrowRequestDTO);

    List<BorrowRequestDTO> borrowRequestToDTOSet(List<BorrowRequest> borrowRequests);

    List<BorrowRequest> borrowRequestToEntitySet(List<BorrowRequestDTO> borrowRequestDTOs);
}