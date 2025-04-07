package nl.utwente.ps.inventory.task;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.utils.ReturnDueDate;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.util.*;

@Service
public class ScheduledReturnReminderTask {

    private final BorrowItemService borrowItemService;
    private final UserService userService;
    private final EmailService emailService;

    @Value("${inventory.return-reminder.zone}")
    private String zoneName;

    public ScheduledReturnReminderTask(BorrowItemService borrowItemService, UserService userService, EmailService emailService) {
        this.borrowItemService = borrowItemService;
        this.userService = userService;
        this.emailService = emailService;
    }

    @Scheduled(cron = "${inventory.return-reminder.cron}", zone = "${inventory.return-reminder.zone}")
    public void executeReturnReminderTask() {

        List<BorrowItemDTO> items;
        Map<ReturnDueDate, List<BorrowItemDTO>> reminderItems;

        boolean listsEmpty;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());

        ZoneId zoneId = ZoneId.of(zoneName);
        // truncate the date with days to make sure before is actually the previous day
        ZonedDateTime now = ZonedDateTime.now(zoneId).truncatedTo(ChronoUnit.DAYS);

        for (UserDTO user: userService.findAllUsers()) {
            items = borrowItemService.getAllBorrowItemsByUserId(user.getId());
            reminderItems = new HashMap<>();

            for (BorrowItemDTO item: items) {
                // already returned
                if (item.getReturnDate() != null) continue;

                ZonedDateTime until = ZonedDateTime.ofInstant(Instant.ofEpochSecond(item.getBorrowedUntil()), zoneId);

                for (ReturnDueDate dueDate : ReturnDueDate.values()) {
                    if (until.isBefore(dueDate.getBeforeDate(now))) {
                        if (!reminderItems.containsKey(dueDate)) {
                            reminderItems.put(dueDate, new ArrayList<>());
                        }
                        reminderItems.get(dueDate).add(item);
                    }
                }
            }

            if (!reminderItems.isEmpty()) {
                emailService.sendBorrowReturnReminder(user, reminderItems);
            }

        }
    }



}
