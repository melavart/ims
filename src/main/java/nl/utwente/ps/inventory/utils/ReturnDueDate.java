package nl.utwente.ps.inventory.utils;

import lombok.Getter;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.function.UnaryOperator;

public enum ReturnDueDate {
    /**
     * Everything that is due before today
     */
    OVERDUE(d -> d, "Overdue"),

    /**
     * Everything that is due before tomorrow
     */
    TODAY(d -> d.plusDays(1), "Due Today"),

    /**
     * Everything that is due before today +2 days
     */
    TOMORROW(d -> d.plusDays(2), "Due Tomorrow"),

    /**
     * Everything that is due before next week monday
     */
    THIS_WEEK(d -> getFirstDayOfWeek(d).plusWeeks(1), "Due This Week"),

    /**
     * Everything that is due in twee weeks (this week + 2 weeks on monday)
     */
    NEXT_WEEK(d -> getFirstDayOfWeek(d).plusWeeks(2), "Due Next Week"),
    ;

    private final UnaryOperator<ZonedDateTime> lambda;
    @Getter
    private final String name;

    /**
     * @param lambda Function which converts a ZonedDateTime to a date before which the item is due
     * @param name   the name of the due date when shown in emails
     */
    ReturnDueDate(UnaryOperator<ZonedDateTime> lambda, String name) {
        this.lambda = lambda;
        this.name = name;
    }

    public static Set<ReturnDueDate> getNotificationDueDates() {
        return Set.of(
                OVERDUE,
                TODAY,
                TOMORROW
        );
    }

    /**
     * Get the first day of the week the given date is in
     *
     * @param date the date
     * @return the first date of the week of the given date
     */
    public static ZonedDateTime getFirstDayOfWeek(ZonedDateTime date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        // subtract 1, since monday=1 which is the first day of the week
        return date.minusDays(dayOfWeek.getValue() - 1L);
    }

    /**
     * Get the date before which the return is due
     *
     * @param date the time which should be converted
     * @return the converted time as the resulting before date
     */
    public ZonedDateTime getBeforeDate(ZonedDateTime date) {
        return this.lambda.apply(date);
    }

}
