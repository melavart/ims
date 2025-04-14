package nl.utwente.ps.inventory.api.order;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReceivedOrderDTO {

    OrderDTO order;

    BaseCollectionDTO collection;

}
