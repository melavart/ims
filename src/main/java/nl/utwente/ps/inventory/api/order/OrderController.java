package nl.utwente.ps.inventory.api.order;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/")
    public List<OrderDTO> getAllOrders() {
        return orderService.getAllOrders();
    }

    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('Employee')")
    public OrderDTO createOrder(@RequestBody OrderDTO order) {
        return orderService.createOrder(order);
    }

    @GetMapping("/{orderId}")
    public OrderDTO getOrder(@PathVariable Integer orderId) {
        return orderService.getOrderById(orderId);
    }

    @PutMapping("/{orderId}")
    @PreAuthorize("hasAuthority('Employee')")
    public OrderDTO updateOrder(@PathVariable Integer orderId, @RequestBody OrderDTO order) {
        order.setId(orderId);
        return orderService.updateOrder(order);
    }

    @DeleteMapping("/{orderId}")
    @PreAuthorize("hasAuthority('Employee')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Integer orderId) {
        orderService.removeOrder(orderId);
    }

    @PostMapping("/{orderId}/receive")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('Employee')")
    public ReceivedOrderDTO receiveOrder(@PathVariable Integer orderId) {
        return orderService.receiveOrder(orderId);
    }

}
