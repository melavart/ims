package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.exception.BorrowItemNotFoundException;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.repository.BorrowItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorrowItemService {

    private final BorrowItemRepository borrowItemRepository;
    private final BorrowItemMapper borrowItemMapper;

    public List<BorrowItemDTO> getAllBorrowItemsByUserId(Integer userId) {
        return borrowItemRepository.findAllByUserId(userId)
                .stream()
                .map(borrowItemMapper::borrowItemToBorrowItemDTO)
                .collect(Collectors.toList());
    }

    public List<BorrowItemDTO> getAllBorrowItemsByRequestId(Integer requestId) {
        return borrowItemRepository.findAllByRequestId(requestId)
                .stream()
                .map(borrowItemMapper::borrowItemToBorrowItemDTO)
                .collect(Collectors.toList());
    }

    public BorrowItemDTO getBorrowItemById(Integer id) {
        BorrowItem borrowItem = borrowItemRepository.findById(id)
                .orElseThrow(() -> new BorrowItemNotFoundException(id));
        return borrowItemMapper.borrowItemToBorrowItemDTO(borrowItem);
    }

    public BorrowItemDTO createBorrowItem(BorrowItemDTO borrowItemDTO) {
        BorrowItem borrowItem = borrowItemMapper.borrowItemDTOToBorrowItem(borrowItemDTO);
        BorrowItem savedBorrowItem = borrowItemRepository.save(borrowItem);
        return borrowItemMapper.borrowItemToBorrowItemDTO(savedBorrowItem);
    }

    public BorrowItemDTO updateBorrowItem(Integer borrowedItemId, BorrowItemDTO updatedBorrowItemDTO) {
        BorrowItem existingBorrowItem = borrowItemRepository.findById(borrowedItemId)
                .orElseThrow(() -> new BorrowItemNotFoundException(borrowedItemId));

        BorrowItem updatedBorrowItem = borrowItemMapper.borrowItemDTOToBorrowItem(updatedBorrowItemDTO);
        existingBorrowItem.setUser(updatedBorrowItem.getUser());
        existingBorrowItem.setItemCollection(updatedBorrowItem.getItemCollection());
        existingBorrowItem.setItem(updatedBorrowItem.getItem());
        existingBorrowItem.setRequest(updatedBorrowItem.getRequest());
        existingBorrowItem.setQuantity(updatedBorrowItem.getQuantity());
        existingBorrowItem.setBorrowDate(updatedBorrowItem.getBorrowDate());
        existingBorrowItem.setBorrowDuration(updatedBorrowItem.getBorrowDuration());
        existingBorrowItem.setReturnDate(updatedBorrowItem.getReturnDate());

        BorrowItem savedBorrowItem = borrowItemRepository.save(existingBorrowItem);
        return borrowItemMapper.borrowItemToBorrowItemDTO(savedBorrowItem);
    }

    public void deleteBorrowItem(Integer id) {
        borrowItemRepository.deleteById(id);
    }

    public void deleteAll() {
        borrowItemRepository.deleteAll();
    }
}
