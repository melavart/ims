package nl.utwente.ps.inventory.api.order;

import org.springframework.http.HttpStatus;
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
    public OrderDTO createOrder(@RequestBody OrderDTO order) {
        return orderService.createOrder(order);
    }

    @GetMapping("/{orderId}")
    public OrderDTO getOrder(@PathVariable Integer orderId) {
        return orderService.getOrderById(orderId);
    }

    @PutMapping("/{orderId}")
    public OrderDTO updateOrder(@PathVariable Integer orderId, @RequestBody OrderDTO order) {
        order.setId(orderId);
        return orderService.updateOrder(order);
    }

    @DeleteMapping("/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Integer orderId) {
        orderService.removeOrder(orderId);
    }

    @PostMapping("/{orderId}/receive")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceivedOrderDTO receiveOrder(@PathVariable Integer orderId) {
        return orderService.receiveOrder(orderId);
    }

}
