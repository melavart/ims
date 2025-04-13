package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum DamageCondition implements BaseValueEnum {

    MINOR(0),
    MODERATE(1),
    SEVERE(2),
    IRREPARABLE(3);

    private final Integer value;

    DamageCondition(Integer value) {
        this.value = value;
    }

    @JsonCreator
    public static DamageCondition fromValue(Integer value) {
        return BaseValueEnum.fromValue(DamageCondition.class, value);
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }

    public ItemCondition toItemCondition() {
        return switch (this) {
            case MINOR, MODERATE -> ItemCondition.DAMAGED;
            case SEVERE, IRREPARABLE -> ItemCondition.BROKEN;
        };
    }
}
