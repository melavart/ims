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
    @Mappings({
            @Mapping(target = "userId", source = "user.id"),
            @Mapping(target = "supervisorId", source = "supervisor.id"),
            @Mapping(target = "status", source = "status"),
            @Mapping(target = "requestDate", source = "requestDate"),
            @Mapping(target = "responseDate", source = "responseDate")
    })

    BorrowRequestDTO borrowRequestToBorrowRequestDTO(BorrowRequest borrowRequest);

    BorrowRequest borrowRequestDTOToBorrowRequest(BorrowRequestDTO borrowRequestDTO);

    List<BorrowRequestDTO> borrowRequestToDTOSet(List<BorrowRequest> borrowRequests);

    List<BorrowRequest> borrowRequestToEntitySet(List<BorrowRequestDTO> borrowRequestDTOs);
}