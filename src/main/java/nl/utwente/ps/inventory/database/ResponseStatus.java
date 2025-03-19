package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ResponseStatus implements BaseValueEnum {
    PENDING(0),
    APPROVED(1),
    REJECTED(2)
    ;

    private final Integer value;

    ResponseStatus(Integer value) {
        this.value = value;
    }

    @JsonCreator
    public static ResponseStatus fromValue(Integer value) {
        return BaseValueEnum.fromValue(ResponseStatus.class, value);
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }
}
