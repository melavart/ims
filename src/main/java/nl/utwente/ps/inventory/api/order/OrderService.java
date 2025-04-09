package nl.utwente.ps.inventory.api.order;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.metamodel.PluralAttribute;
import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.projects.ProjectDTO;
import nl.utwente.ps.inventory.api.projects.ProjectService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.OrderMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.repository.ItemOrderRepository;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {


    private final OrderMapper orderMapper;
    private final ItemOrderRepository itemOrderRepository;
    private final CollectionService collectionService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final CollectionMapper collectionMapper;
    private final ProjectService projectService;

    public OrderService(OrderMapper orderMapper, ItemOrderRepository itemOrderRepository, CollectionService collectionService, UserService userService, UserMapper userMapper, CollectionMapper collectionMapper, ProjectService projectService) {
        this.orderMapper = orderMapper;
        this.itemOrderRepository = itemOrderRepository;
        this.collectionService = collectionService;
        this.userService = userService;
        this.userMapper = userMapper;
        this.collectionMapper = collectionMapper;
        this.projectService = projectService;
    }

    public OrderDTO createOrder(OrderDTO orderDTO) {
        // make sure the ID is not set
        orderDTO.setId(null);
        // set the order date if it does not exist
        if (orderDTO.getOrderDate() == null) {
            orderDTO.setOrderDate(UnixTime.getCurrentTime());
        }

        if (orderDTO.getQuantity() <= 0) {
            throw new InvalidOrderException("Quantity must be greater than 0");
        }

        // validate the user and collection
        // this will throw not found exceptions when they do not exist
        userService.findUserById(orderDTO.getUserId());
        collectionService.getCollectionById(orderDTO.getCollectionId());
        if (orderDTO.getProjectId() != null) projectService.getProjectById(orderDTO.getProjectId());

        // add the order
        ItemOrder order = orderMapper.toEntity(orderDTO);
        order = itemOrderRepository.save(order);
        return orderMapper.toDTO(order);
    }

    public void removeOrder(Integer orderId) {
        ItemOrder order = itemOrderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        itemOrderRepository.delete(order);
    }

    public OrderDTO updateOrder(OrderDTO updatedOrder) {
        // check if the order exists
        OrderDTO order = getOrderById(updatedOrder.getId());

        if (updatedOrder.getQuantity() <= 0) {
            throw new InvalidOrderException("Quantity must be greater than 0");
        }
        order.setQuantity(updatedOrder.getQuantity());



        return orderMapper.toDTO(itemOrderRepository.save(orderMapper.toEntity(updatedOrder)));

    }

    public ReceivedOrderDTO receiveOrder(Integer orderId) {
        OrderDTO order = getOrderById(orderId);

        BaseCollectionDTO collection;
        try {
            userService.findUserById(order.getUserId());
            collection = collectionService.getCollectionById(orderId);

        } catch (Exception e) {
            // if user or collection does not exist anymore, the order should also be removed
            removeOrder(orderId);
            throw new OrderNotFoundException(orderId);
        }


        ReceivedOrderDTO receivedOrder;
        // add the ordered items to the system
        if (collection.getType() == ItemCollectionType.UNIQUE) {
            // TODO add projects to individual items
            List<ItemDTO> items = collectionService.addItems(collection, order.getQuantity());
            receivedOrder = new UniqueReceivedOrderDTO(order, collection, items);
        } else {
            if (collection.getType() == ItemCollectionType.BULK) {
                collectionService.updateCollectionAvailableQuantity(collection.getId(), order.getQuantity());
            }

            receivedOrder = new ReceivedOrderDTO(order, collection);
        }

        // remove the order from the system
        removeOrder(order.getId());

        return receivedOrder;
    }

    public OrderDTO getOrderById(Integer orderId) {
        ItemOrder order = itemOrderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        return orderMapper.toDTO(order);
    }

    public List<OrderDTO> getAllOrders() {
        List<ItemOrder> orders = itemOrderRepository.findAll();
        return orders.stream().map(orderMapper::toDTO).collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByUserId(Integer userId) {
        User user = userMapper.toEntity(userService.findUserById(userId));
        List<ItemOrder> orders = itemOrderRepository.findAllByUser(user);
        return orders.stream().map(orderMapper::toDTO).collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByCollectionId(Integer collectionId) {
        BaseCollectionDTO collectionDTO = collectionService.getCollectionById(collectionId);
        ItemCollection itemCollection = collectionMapper.collectionToCollectionEntity(collectionDTO);

        List<ItemOrder> orders = itemOrderRepository.findAllByItemCollection(itemCollection);
        return orders.stream().map(orderMapper::toDTO).collect(Collectors.toList());
    }

}
