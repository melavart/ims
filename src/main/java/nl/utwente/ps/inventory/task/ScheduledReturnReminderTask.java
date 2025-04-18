package nl.utwente.ps.inventory.task;

import lombok.Getter;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.utils.ReturnDueDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ScheduledReturnReminderTask {

    private final BorrowItemService borrowItemService;
    private final UserService userService;
    private final EmailService emailService;

    @Value("${inventory.return-reminder.zone}")
    @Getter
    private String zoneName;

    @Value("${inventory.return-reminder.overview-day}")
    private Integer overviewDay;

    public ScheduledReturnReminderTask(BorrowItemService borrowItemService, UserService userService, EmailService emailService) {
        this.borrowItemService = borrowItemService;
        this.userService = userService;
        this.emailService = emailService;
    }

    @Scheduled(cron = "${inventory.return-reminder.cron}", zone = "${inventory.return-reminder.zone}")
    public void executeReturnReminderTask() {

        // get the current time
        ZonedDateTime now = getCurrentDateTime();

        // get if the current day of the week is the overview day
        boolean isOverviewDay = overviewDay.equals(now.getDayOfWeek().getValue());

        for (UserDTO user : userService.findAllUsers()) {
            Map<ReturnDueDate, List<BorrowItemDTO>> reminderItems = getReminderItemsFromUser(user, now);

            // only send email if the reminder items contain at least 1 notifiction due date
            // so only send emails when items are overdue, due today or due tomorrow
            if (isOverviewDay || containsNotificationDueDate(reminderItems.keySet())) {
                emailService.sendBorrowReturnReminder(user, reminderItems);
            }


        }
    }

    /**
     * Checks whether any of the notification due dates is inside the given due dates
     *
     * @param dueDates the due dates to check
     * @return if there is a due date that is in ReturnDueDate.getNotificationDueDates()
     */
    public boolean containsNotificationDueDate(Set<ReturnDueDate> dueDates) {
        Set<ReturnDueDate> notificationDates = ReturnDueDate.getNotificationDueDates();
        return dueDates.stream().anyMatch(notificationDates::contains);
    }

    /**
     * Get the current date time in the timezone defined by the settings truncated to days.
     *
     * @return the current date time
     */
    public ZonedDateTime getCurrentDateTime() {
        return ZonedDateTime.now(ZoneId.of(zoneName)).truncatedTo(ChronoUnit.DAYS);
    }

    /**
     * Get the reminder items from the user
     *
     * @param user the user who has borrowed items
     * @param now  the date to which the borrowed items are compared
     * @return all reminder items mapped by their due date
     */
    public Map<ReturnDueDate, List<BorrowItemDTO>> getReminderItemsFromUser(UserDTO user, ZonedDateTime now) {
        // get all borrowed items of the user
        List<BorrowItemDTO> items = borrowItemService.getBorrowedItemsByUser(user.getId(), true);


        Map<ReturnDueDate, List<BorrowItemDTO>> reminderItems = new EnumMap<>(ReturnDueDate.class);
        if (items.isEmpty()) return reminderItems;


        for (BorrowItemDTO item : items) {
            // make sure it is not already returned
            if (item.getReturnDate() != null) continue;

            ZonedDateTime until = ZonedDateTime.ofInstant(Instant.ofEpochSecond(item.getBorrowedUntil()), now.getZone());

            for (ReturnDueDate dueDate : ReturnDueDate.values()) {
                if (until.isBefore(dueDate.getBeforeDate(now))) {
                    reminderItems.computeIfAbsent(dueDate, k -> new ArrayList<>()).add(item);
                }
            }
        }

        return reminderItems;
    }


}
