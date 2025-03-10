package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ItemCondition implements BaseValueEnum {

    GOOD(0),
    DAMAGED(1),
    BROKEN(2),
    ;

    private final Integer value;

    ItemCondition(Integer value) {
        this.value = value;
    }

    @JsonCreator
    public static ItemCondition fromValue(Integer value) {
        return BaseValueEnum.fromValue(ItemCondition.class, value);
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }
}
