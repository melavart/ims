package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.damage.CreateItemDamageDTO;
import nl.utwente.ps.inventory.api.damage.ItemDamageDTO;
import nl.utwente.ps.inventory.database.ItemDamage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CollectionMapper.class, ItemMapper.class, CategoryMapper.class, BorrowItemMapper.class})
public interface ItemDamageMapper {
    ItemDamageDTO damageToDamageDTO(ItemDamage itemDamage);

    ItemDamageDTO createDamageDTOToItemDamageDTO(CreateItemDamageDTO createItemDamageDTO);

    CreateItemDamageDTO damageDTOToItemDamageDTO(ItemDamageDTO createItemDamageDTO);

    ItemDamage damageToDamageEntity(ItemDamageDTO itemDamageDTO);

    List<ItemDamageDTO> damageToDTOList(List<ItemDamage> entityList);

    List<ItemDamage> damageToEntityList(List<ItemDamageDTO> DTOs);

}
