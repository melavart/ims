package nl.utwente.ps.inventory.api.order;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;
import nl.utwente.ps.inventory.api.collection.ItemDTO;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UniqueReceivedOrderDTO extends ReceivedOrderDTO {

    List<ItemDTO> items;

    public UniqueReceivedOrderDTO(OrderDTO order, BaseCollectionDTO collection, List<ItemDTO> items) {
        super(order, collection);
        this.items = items;
    }


}
