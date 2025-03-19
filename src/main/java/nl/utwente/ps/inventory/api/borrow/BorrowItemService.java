package nl.utwente.ps.inventory.api.borrow;
import nl.utwente.ps.inventory.api.exception.BorrowItemNotFoundException;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.repository.BorrowItemRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowItemService {

    private final BorrowItemRepository borrowItemRepository;

    public List<BorrowItem> getAllBorrowItems(){
        return borrowItemRepository.findAll();
    }

    public BorrowItem getBorrowItemById(Integer id) {
        return borrowItemRepository.findById(id)
                .orElseThrow(() -> new BorrowItemNotFoundException(id));
    }

    public BorrowItem createBorrowItem(BorrowItem borrowItem) {
        return borrowItemRepository.save(borrowItem);
    }

    public BorrowItem updateBorrowItem(Integer id, BorrowItem updatedBorrowItem) {
        BorrowItem borrowItem = borrowItemRepository.findById(id)
                .orElseThrow(() -> new BorrowItemNotFoundException(id));

        borrowItem.setUser(updatedBorrowItem.getUser());
        borrowItem.setItemCollection(updatedBorrowItem.getItemCollection());
        borrowItem.setItem(updatedBorrowItem.getItem());
        borrowItem.setRequest(updatedBorrowItem.getRequest());
        borrowItem.setQuantity(updatedBorrowItem.getQuantity());
        borrowItem.setBorrowDate(updatedBorrowItem.getBorrowDate());
        borrowItem.setBorrowDuration(updatedBorrowItem.getBorrowDuration());
        borrowItem.setReturnDate(updatedBorrowItem.getReturnDate());

        return borrowItemRepository.save(borrowItem);
    }

    public void deleteBorrowItem(Integer id) {
        borrowItemRepository.deleteById(id);
    }

    public void deleteAll() {
        borrowItemRepository.deleteAll();
    }
}
