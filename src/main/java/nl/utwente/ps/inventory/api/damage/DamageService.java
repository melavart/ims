package nl.utwente.ps.inventory.api.damage;

import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.exception.DamageReportNotFoundException;
import nl.utwente.ps.inventory.api.exception.ItemNotFoundException;
import nl.utwente.ps.inventory.database.ItemCollectionType;
import nl.utwente.ps.inventory.database.ItemCondition;
import nl.utwente.ps.inventory.database.ItemDamage;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.ItemDamageMapper;
import nl.utwente.ps.inventory.repository.ItemDamageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DamageService {

    private final ItemDamageRepository damageRepository;
    private final ItemDamageMapper damageMapper;
    private final BorrowItemService borrowService;
    private final BorrowItemMapper borrowItemMapper;
    private final ItemService itemService;
    private final CollectionService collectionService;

    public DamageService(ItemDamageRepository damageRepository, ItemDamageMapper damageMapper, BorrowItemService borrowService, BorrowItemMapper borrowItemMapper, ItemService itemService, CollectionService collectionService) {
        this.damageRepository = damageRepository;
        this.damageMapper = damageMapper;
        this.borrowService = borrowService;
        this.borrowItemMapper = borrowItemMapper;
        this.itemService = itemService;
        this.collectionService = collectionService;
    }

    @Transactional
    public List<ItemDamageDTO> getAllDamageReports() {
        return damageMapper.damageToDTOList(damageRepository.findAll());
    }

    @Transactional
    public ItemDamageDTO getDamageReportById(Integer reportId) {
        Optional<ItemDamage> damageReport = damageRepository.findById(reportId);
        return damageMapper.damageToDamageDTO(damageReport.orElseThrow(() -> new DamageReportNotFoundException(reportId)));
    }

    @Transactional
    public void updateDamageReport(Integer id, ItemDamageDTO updatedItem) {
        damageMapper.damageToDamageDTO(damageRepository.findById(id)
                .map(itemDamage -> {
                    itemDamage.setBorrow(borrowItemMapper.toEntity(updatedItem.getBorrow()));
                    itemDamage.setDamageCondition(updatedItem.getDamageCondition());
                    itemDamage.setQuantity(updatedItem.getQuantity());
                    itemDamage.setDescription(updatedItem.getDescription());
                    itemDamage.setReportedDate(updatedItem.getReportedDate());
                    return damageRepository.save(itemDamage);
                })
                .orElseThrow(() -> new DamageReportNotFoundException(id)));
    }

    @Transactional
    public ItemDamageDTO createDamageReport(CreateItemDamageDTO createDamageReport) {

        ItemDamageDTO newDamageReport = damageMapper.createDamageDTOToItemDamageDTO(createDamageReport);
        BorrowItemDTO borrow = borrowService.getBorrowItemById(createDamageReport.getBorrowId());
        newDamageReport.setBorrow(borrow);

        changeItemDamageCondition(borrow, createDamageReport.getDamageCondition().toItemCondition(), createDamageReport);

        ItemDamage damageReportEntity = damageMapper.damageToDamageEntity(newDamageReport);

        return damageMapper.damageToDamageDTO(damageRepository.save(damageReportEntity));
    }


    @Transactional
    public void changeItemDamageCondition(BorrowItemDTO borrow, ItemCondition condition, CreateItemDamageDTO createDamageReport) {
        CollectionDTO collection = collectionService.getCollectionById(borrow.getItemCollectionId());
        ItemDTO item = itemService.getItemById(borrow.getItemId());
        //if the collection is unique change the state of the items
        if (collection.getType() == ItemCollectionType.UNIQUE) {
            item.setCondition(condition);
            itemService.updateItem(item.getId(), item);
            Integer quantity = collection.getAvailableQuantity() - createDamageReport.getQuantity();
            collectionService.updateCollectionAvailableQuantity(collection.getId(), quantity);
        }
        //if the collection is bulk make less items available
        else if (collection.getType() == ItemCollectionType.BULK) {
            collection.setAvailableQuantity(collection.getAvailableQuantity() - createDamageReport.getQuantity());
        }
    }

    @Transactional
    public List<ItemDamageDTO> getDamageReportsByItemId(@NonNull Integer collectionId,Integer itemId) {
        List<BorrowItemDTO> borrowsItem = borrowService.getBorrowItemHistory(collectionId, itemId);
        List<ItemDamage> damages = new ArrayList<>();
        for (BorrowItemDTO borrowItem : borrowsItem) {
            try {
                List<ItemDamage> reportsBorrow = damageRepository.findAllByBorrowId(borrowItem.getId()).orElseThrow(() -> new DamageReportNotFoundException(""));
                damages.addAll(reportsBorrow);
                System.out.println(damages);
            }catch (Exception e) {
                //ignore
            }
        }
        return damageMapper.damageToDTOList(damages);
    }

    @Transactional
    public void deleteDamageReport(Integer reportId) {
        damageRepository.deleteById(reportId);
    }

}
