package nl.utwente.ps.inventory.api;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.damage.CreateItemDamageDTO;
import nl.utwente.ps.inventory.api.damage.DamageService;
import nl.utwente.ps.inventory.api.damage.ItemDamageDTO;
import nl.utwente.ps.inventory.api.exception.DamageReportAlreadyExistsException;
import nl.utwente.ps.inventory.database.DamageCondition;
import nl.utwente.ps.inventory.database.ItemDamage;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.ItemDamageMapper;
import nl.utwente.ps.inventory.utils.ApiUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
public class ItemDamageTest {
    @Autowired
    private DamageService damageService;
    @Autowired
    private ItemDamageMapper itemDamageMapper;
    @Autowired
    private BorrowItemMapper borrowItemMapper;
    @Autowired
    private ApiUtils apiUtils;

    BorrowItemDTO borrow;
    ItemDamageDTO damage;
    ItemDamage entity;

    @BeforeEach
    void init() {
        borrow = apiUtils.createBorrowItemForDamageReport();
        damage = new ItemDamageDTO(null,borrow, "Broken GPIO pin", DamageCondition.IRREPARABLE, 	1766307171L, 1);
        entity = new ItemDamage(null,borrowItemMapper.toEntity(borrow),damage.getDescription(),damage.getDamageCondition(),damage.getReportedDate(),damage.getQuantity());
    }
    @Test
    void testMapping(){
        assertEquals(entity, itemDamageMapper.damageToDamageEntity(damage));
        assertEquals(damage, itemDamageMapper.damageToDamageDTO(entity));
    }
    @Test
    void testCreateItemDamage(){
        CreateItemDamageDTO create = new CreateItemDamageDTO(damage.getId(), damage.getDescription(), damage.getDamageCondition(), damage.getReportedDate(), damage.getQuantity(), damage.getBorrow().getId());
        ItemDamageDTO created = damageService.createDamageReport(create);
        assertEquals(damage.getDescription(), created.getDescription());
        assertEquals(damage.getDamageCondition(), created.getDamageCondition());
        assertEquals(damage.getReportedDate(), created.getReportedDate());
        assertEquals(damage.getQuantity(), created.getQuantity());
        assertEquals(damage.getBorrow(), created.getBorrow());
        assertEquals(created, damageService.getDamageReportById(created.getId()));
        assertThrows(DamageReportAlreadyExistsException.class, () -> damageService.createDamageReport(create));

    }



}
