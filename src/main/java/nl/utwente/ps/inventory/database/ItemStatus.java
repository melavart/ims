package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ItemStatus implements BaseValueEnum {

    AVAILABLE(0),
    BORROWED(1),
    UNAVAILABLE(2);

    private final Integer value;

    ItemStatus(Integer value) {
        this.value = value;
    }

    @JsonCreator
    public static ItemStatus fromValue(Integer value) {
        return BaseValueEnum.fromValue(ItemStatus.class, value);
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }
}
