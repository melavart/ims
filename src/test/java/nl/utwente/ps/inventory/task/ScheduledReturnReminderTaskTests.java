package nl.utwente.ps.inventory.task;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.utils.ApiUtils;
import nl.utwente.ps.inventory.utils.ReturnDueDate;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ScheduledReturnReminderTaskTests {

    @Autowired
    private ScheduledReturnReminderTask scheduledReturnReminderTask;
    @Autowired
    private ApiUtils apiUtils;

    @Test
    void testCurrentDateTime() {

        Long seconds = UnixTime.getCurrentTime();
        ZoneId timeZone = ZoneId.of(scheduledReturnReminderTask.getZoneName());

        ZonedDateTime expectedTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(seconds), timeZone);
        ZonedDateTime actualTime = scheduledReturnReminderTask.getCurrentDateTime();

        assertEquals(timeZone, actualTime.getZone());
        assertEquals(expectedTime.truncatedTo(ChronoUnit.DAYS), actualTime);
    }


    @Test
    void testGetReminderItemsFromUser() {

        UserDTO user = apiUtils.createUser(Role.EMPLOYEE);
        ApiUtils.InitializedItemCollection objects = apiUtils.initializeItemCollection();

        Long currentTime = UnixTime.getCurrentTime();

        // item should be due tomorrow
        Long borrowedUntil = currentTime + UnixTime.DAY;
        BorrowItemDTO borrow = apiUtils.createBorrowItemFromCollection(user, objects.itemCollection(), borrowedUntil);

        ZonedDateTime now = scheduledReturnReminderTask.getCurrentDateTime();
        Map<ReturnDueDate, List<BorrowItemDTO>> dueItems = scheduledReturnReminderTask.getReminderItemsFromUser(user, now);

        assertFalse(dueItems.isEmpty());

        assertNotNull(dueItems.get(ReturnDueDate.TOMORROW));
        assertEquals(borrow, dueItems.get(ReturnDueDate.TOMORROW).getFirst());
    }

}
