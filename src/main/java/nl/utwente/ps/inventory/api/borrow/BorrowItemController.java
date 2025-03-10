package nl.utwente.ps.inventory.api.borrow;
//
//import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
//import nl.utwente.ps.inventory.database.BorrowItem;
//import nl.utwente.ps.inventory.database.User;
//import nl.utwente.ps.inventory.database.ItemCollection;
//import nl.utwente.ps.inventory.database.Item;
//import nl.utwente.ps.inventory.database.BorrowRequest;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/borrowItem")
public class BorrowItemController {
//
//    private final BorrowItemService borrowItemService;
//    private final UserService userService;
//    private final ItemCollectionService itemCollectionService;
//    private final ItemService itemService;
//    private final BorrowRequestService borrowRequestService;
//
//    public BorrowItemController(BorrowItemService borrowItemService, UserService userService, ItemCollectionService itemCollectionService, ItemService itemService, BorrowRequestService borrowRequestService) {
//        this.borrowItemService = borrowItemService;
//        this.userService = userService;
//        this.itemCollectionService = itemCollectionService;
//        this.itemService = itemService;
//        this.borrowRequestService = borrowRequestService;
//    }
//
//    @GetMapping("/")
//    public List<BorrowItem> all() {
//        return borrowItemService.getAllBorrowItems();
//    }
//
//    @PostMapping("/")
//    public BorrowItem newBorrowItem(@RequestBody BorrowItemDTO body) {
//        User user = userService.findById(body.getUserId())
//                .orElseThrow(() -> new UserNotFoundException(body.getUserId()));
//        ItemCollection itemCollection = itemCollectionService.findById(body.getItemCollectionId())
//                .orElseThrow(() -> new ItemCollectionNotFoundException(body.getItemCollectionId()));
//        Item item = body.getItemId() != null ? itemService.findById(body.getItemId())
//                .orElse(null) : null;
//        BorrowRequest request = body.getRequestId() != null ? borrowRequestService.findById(body.getRequestId())
//                .orElse(null) : null;
//
//        BorrowItem borrowItem = body.createBorrowItem(user, itemCollection, item, request);
//        return borrowItemService.createBorrowItem(borrowItem);
//    }
//
//    @GetMapping("/{id}")
//    public BorrowItem one(@PathVariable Integer id) {
//        return borrowItemService.getBorrowItemById(id);
//    }
//
//    @DeleteMapping("/{id}")
//    public void deleteBorrowItem(@PathVariable Integer id) {
//        borrowItemService.deleteBorrowItem(id);
//    }
//
//    @PutMapping("/{id}")
//    public BorrowItem updateBorrowItem(@PathVariable Integer id, @RequestBody BorrowItemDTO body) {
//        User user = userService.findById(body.getUserId())
//                .orElseThrow(() -> new UserNotFoundException(body.getUserId()));
//        ItemCollection itemCollection = itemCollectionService.findById(body.getItemCollectionId())
//                .orElseThrow(() -> new ItemCollectionNotFoundException(body.getItemCollectionId()));
//        Item item = body.getItemId() != null ? itemService.findById(body.getItemId())
//                .orElse(null) : null;
//        BorrowRequest request = body.getRequestId() != null ? borrowRequestService.findById(body.getRequestId())
//                .orElse(null) : null;
//
//        BorrowItem borrowItem = body.createBorrowItem(user, itemCollection, item, request);
//        return borrowItemService.updateBorrowItem(id, borrowItem);
//    }
}