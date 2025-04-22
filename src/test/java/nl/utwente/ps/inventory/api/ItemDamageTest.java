package nl.utwente.ps.inventory.api;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.damage.CreateItemDamageDTO;
import nl.utwente.ps.inventory.api.damage.DamageService;
import nl.utwente.ps.inventory.api.damage.ItemDamageDTO;
import nl.utwente.ps.inventory.api.exception.DamageReportAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.DamageReportNotFoundException;
import nl.utwente.ps.inventory.database.DamageCondition;
import nl.utwente.ps.inventory.database.ItemCondition;
import nl.utwente.ps.inventory.database.ItemDamage;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.ItemDamageMapper;
import nl.utwente.ps.inventory.utils.ApiUtils;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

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

    ItemDamageDTO damage;
    ItemDamage entity;
    @Autowired
    private ItemService itemService;

    @BeforeEach
    void init() {
        apiUtils.deleteAll();
    }
    @Test
    void testMapping(){
        BorrowItemDTO borrow = apiUtils.createBorrowItemForDamageReport();
        damage = new ItemDamageDTO(null,borrow, "Broken GPIO pin", DamageCondition.IRREPARABLE, 	1766307171L, 1);
        entity = new ItemDamage(null,borrowItemMapper.toEntity(borrow),damage.getDescription(),damage.getDamageCondition(),damage.getReportedDate(),damage.getQuantity());
        assertEquals(entity, itemDamageMapper.damageToDamageEntity(damage));
        assertEquals(damage, itemDamageMapper.damageToDamageDTO(entity));
    }
    @Test
    void testCreateItemDamage(){
        BorrowItemDTO borrow = apiUtils.createBorrowItemForDamageReport();

        Long now = UnixTime.getCurrentTime();

        damage = new ItemDamageDTO(null,borrow, "Broken GPIO pin", DamageCondition.IRREPARABLE, 	now, 1);
        entity = new ItemDamage(null,borrowItemMapper.toEntity(borrow),damage.getDescription(),damage.getDamageCondition(),damage.getReportedDate(),damage.getQuantity());
        CreateItemDamageDTO create = new CreateItemDamageDTO(damage.getId(), damage.getDescription(), damage.getDamageCondition(), damage.getReportedDate(), damage.getQuantity(), damage.getBorrow().getId());
        ItemDamageDTO created = damageService.createDamageReport(create);
        assertEquals(damage.getDescription(), created.getDescription());
        assertEquals(damage.getDamageCondition(), created.getDamageCondition());

        // divide by 10 to account for second differences between the function calls
        assertEquals(damage.getReportedDate()/10, created.getReportedDate()/10);

        assertEquals(damage.getQuantity(), created.getQuantity());
        assertEquals(damage.getBorrow(), created.getBorrow());
        assertEquals(created, damageService.getDamageReportById(created.getId()));
        ItemDTO item = itemService.getItemById(created.getBorrow().getItemId());
        assertEquals(ItemCondition.BROKEN, item.getCondition());
        assertThrows(DamageReportAlreadyExistsException.class, () -> damageService.createDamageReport(create));

    }
    @Test
    void testGetAllReports(){
        BorrowItemDTO borrow1 = apiUtils.createBorrowItemForDamageReport();
        BorrowItemDTO borrow2 = apiUtils.createBorrowItemForDamageReport();
        BorrowItemDTO borrow3 = apiUtils.createBorrowItemForDamageReport();
        CreateItemDamageDTO create1 = new CreateItemDamageDTO(null,"description1", DamageCondition.IRREPARABLE,1745221971L,1,borrow1.getId());
        CreateItemDamageDTO create2 = new CreateItemDamageDTO(null,"description2", DamageCondition.MODERATE,1745221971L,1,borrow2.getId());
        CreateItemDamageDTO create3 = new CreateItemDamageDTO(null,"description3", DamageCondition.MINOR,1745221971L,1,borrow3.getId());
        ItemDamageDTO created1 = damageService.createDamageReport(create1);
        ItemDamageDTO created2 = damageService.createDamageReport(create2);
        ItemDamageDTO created3 = damageService.createDamageReport(create3);
        create1.setId(created1.getId());
        create2.setId(created2.getId());
        create3.setId(created3.getId());
        List<ItemDamageDTO> list = List.of(created1, created2, created3);
        assertEquals( list , damageService.getAllDamageReports());
    }

    @Test
    void testUpdateReport(){
        BorrowItemDTO borrow1 = apiUtils.createBorrowItemForDamageReport();
        CreateItemDamageDTO create1 = new CreateItemDamageDTO(null,"description1", DamageCondition.IRREPARABLE,1745221971L,1,borrow1.getId());
        ItemDamageDTO updated = new ItemDamageDTO(null,borrow1,"description1", DamageCondition.MINOR,1745221971L,1);
        ItemDamageDTO created = damageService.createDamageReport(create1);
        assertEquals(created, damageService.getDamageReportById(created.getId()));
        damageService.updateDamageReport(created.getId(), updated);
        updated.setId(created.getId());
        assertNotEquals(created, damageService.getDamageReportById(created.getId()));
        assertEquals(updated, damageService.getDamageReportById(created.getId()));
    }

    @Test
    void testDeleteReport(){
        BorrowItemDTO borrow1 = apiUtils.createBorrowItemForDamageReport();
        CreateItemDamageDTO create1 = new CreateItemDamageDTO(null,"description1", DamageCondition.IRREPARABLE,1745221971L,1,borrow1.getId());
        ItemDamageDTO created = damageService.createDamageReport(create1);
        assertEquals(created, damageService.getDamageReportById(created.getId()));
        damageService.deleteDamageReport(created.getId());
        assertThrows(DamageReportNotFoundException.class, () -> damageService.getDamageReportById(created.getId()));

    }

    @Test
    void testGetDamageReportByItem() {
        List<BorrowItemDTO> borrows = apiUtils.createMultipleBorrowsSameItem();
        List<ItemDamageDTO> added = new ArrayList<>();
        CreateItemDamageDTO create1;
        Random rnd = new Random();
        for (BorrowItemDTO borrow : borrows) {
            Integer cond = rnd.nextInt(0, 4);
            create1 = new CreateItemDamageDTO(null, "description1", DamageCondition.fromValue(cond), 1745221971L, 1, borrow.getId());
            added.add(damageService.createDamageReport(create1));
        }
        System.out.println(added);
        System.out.println(damageService.getDamageReportsByItemId(borrows.getFirst().getItemCollectionId(), borrows.getFirst().getItemId()));
        assertEquals(added, damageService.getDamageReportsByItemId(borrows.getFirst().getItemCollectionId(), borrows.getFirst().getItemId()));
    }

}
