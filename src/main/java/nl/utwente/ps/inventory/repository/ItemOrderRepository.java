package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemOrder;
import nl.utwente.ps.inventory.database.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemOrderRepository extends JpaRepository<ItemOrder, Integer> {
    List<ItemOrder> findAllByUser(User user);

    List<ItemOrder> findAllByItemCollection(ItemCollection itemCollection);
}
