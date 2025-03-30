package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ItemCollectionType implements BaseValueEnum {
    UNIQUE(0),
    BULK(1),
    INFINITE(2);
    ;

    private final Integer value;

    ItemCollectionType(Integer value) {
        this.value = value;
    }

    @JsonCreator
    public static ItemCollectionType fromValue(Integer value) {
        return BaseValueEnum.fromValue(ItemCollectionType.class, value);
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }
}
