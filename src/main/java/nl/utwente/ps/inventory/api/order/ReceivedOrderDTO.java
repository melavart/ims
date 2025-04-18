package nl.utwente.ps.inventory.api.order;

import lombok.*;
import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ReceivedOrderDTO {

    OrderDTO order;

    BaseCollectionDTO collection;

}
