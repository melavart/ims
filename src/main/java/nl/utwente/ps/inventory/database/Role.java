package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import nl.utwente.ps.inventory.api.role.RoleDTO;

@Getter
public enum Role implements BaseValueEnum {
    GUEST(0, "Guest"),
    EMPLOYEE(1, "Employee"),
    ADMIN(2, "Admin");

    private final Integer id;
    private final String name;

    Role(Integer value, String name) {
        this.id = value;
        this.name = name;
    }

    @JsonCreator
    public static Role fromValue(Integer value) {
        return BaseValueEnum.fromValue(Role.class, value);
    }

    @JsonValue
    public Integer getValue() {
        return id;
    }

}
