package nl.utwente.ps.inventory.api;

import nl.utwente.ps.inventory.api.damage.DamageService;
import nl.utwente.ps.inventory.api.damage.ItemDamageDTO;
import nl.utwente.ps.inventory.mappers.ItemDamageMapper;
import nl.utwente.ps.inventory.utils.ApiUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class ItemDamageTest {
    @Autowired
    private DamageService damageService;
    @Autowired
    private ItemDamageMapper itemDamageMapper;
    @Autowired
    private ApiUtils apiUtils;

    @BeforeEach
    void deleteAll() {
        damageService.deleteAllDamageReports();
    }
    @Test
    void testMapping(){
        apiUtils
        ItemDamageDTO dto =
    }



    @Test
    void testCreateItemDamage() {}
}
