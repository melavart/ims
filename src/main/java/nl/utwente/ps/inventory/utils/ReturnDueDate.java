package nl.utwente.ps.inventory.utils;

import lombok.Getter;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.function.UnaryOperator;

public enum ReturnDueDate {
    OVERDUE(d -> d, "Overdue"),
    TODAY(d -> d.plusDays(1), "Due Today"),
    TOMORROW(d -> d.plusDays(2), "Due Tomorrow"),
    THIS_WEEK(d -> d.truncatedTo(ChronoUnit.WEEKS).plusWeeks(1), "Due This Week"),
    NEXT_WEEK(d -> d.truncatedTo(ChronoUnit.WEEKS).plusWeeks(2), "Due Next Week"),
    ;

    private final UnaryOperator<ZonedDateTime> lambda;
    @Getter
    private final String name;

    /**
     *
     * @param lambda Function which converts a ZonedDateTime to a date before which the item is due
     * @param name the name of the due date when shown in emails
     */
    ReturnDueDate (UnaryOperator<ZonedDateTime> lambda, String name) {
        this.lambda = lambda;
        this.name = name;
    }


    /**
     * Get the date before which the return is due
     * @param now the time which should be converted
     * @return the converted time as the resulting before date
     */
    public ZonedDateTime getBeforeDate(ZonedDateTime now) {
        return this.lambda.apply(now);
    }

}
