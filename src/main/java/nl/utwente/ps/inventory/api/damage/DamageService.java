package nl.utwente.ps.inventory.api.damage;

import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.exception.BorrowItemNotFoundException;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.exception.DamageReportNotFoundException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemDamage;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.ItemDamageMapper;
import nl.utwente.ps.inventory.repository.ItemDamageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DamageService {

    private final ItemDamageRepository damageRepository;
    private final ItemDamageMapper damageMapper;
    private final BorrowItemService borrowService;
    private final BorrowItemMapper borrowItemMapper;

    public DamageService(ItemDamageRepository damageRepository, ItemDamageMapper damageMapper, ItemService itemService, BorrowItemService borrowService, BorrowItemMapper borrowItemMapper) {
        this.damageRepository = damageRepository;
        this.damageMapper = damageMapper;
        this.borrowService = borrowService;
        this.borrowItemMapper = borrowItemMapper;
    }
    @Transactional
    public List<ItemDamageDTO> getAllDamageReports(){
        return  damageMapper.damageToDTOList(damageRepository.findAll());
    }
    @Transactional
    public ItemDamageDTO getDamageReportById(Integer reportId){
        Optional<ItemDamage> damageReport = damageRepository.findById(reportId);
        return damageMapper.damageToDamageDTO(damageReport.orElseThrow(() -> new DamageReportNotFoundException(reportId)));
    }

    @Transactional
    public void updateDamageReport(Integer id, ItemDamageDTO updatedItem) {
        damageMapper.damageToDamageDTO(damageRepository.findById(id)
                .map(existingItem -> {
                    existingItem.setBorrow(borrowItemMapper.borrowItemDTOToBorrowItem(updatedItem.getBorrow()));
                    existingItem.setDamageCondition(updatedItem.getDamageCondition());
                    existingItem.setQuantity(updatedItem.getQuantity());
                    existingItem.setDescription(updatedItem.getDescription());
                    existingItem.setReportedDate(updatedItem.getReportedDate());
                    return damageRepository.save(existingItem);
                })
                .orElseThrow(() -> new DamageReportNotFoundException(id)));
    }

    @Transactional
    public ItemDamageDTO createDamageReport(ItemDamageDTO newDamageReport) {
        ItemDamage damageReportEntity = damageMapper.damageToDamageEntity(newDamageReport);
        if (borrowService.getBorrowItemById(newDamageReport.getBorrow().getId()) != null) {
            //TODO check if the damage report exists already
                return damageMapper.damageToDamageDTO(damageRepository.save(damageReportEntity));
        }
        else throw new BorrowItemNotFoundException(newDamageReport.getBorrow().getId());
    }

    @Transactional
    public void deleteDamageReport(Integer reportId) {
        damageRepository.deleteById(reportId);
    }

}
