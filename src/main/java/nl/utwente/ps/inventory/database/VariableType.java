package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.lang.reflect.InvocationTargetException;

/**
 * Variable types used for Variables linked to categories and item collections
 */
public enum VariableType implements BaseValueEnum {

    BOOL(0, BoolVar.class, Boolean.class),
    INT(1, IntVar.class, Integer.class),
    DOUBLE(2, DoubleVar.class, Double.class),
    STRING(3, StringVar.class, String.class),
    ;

    private final Integer value;

    private final Class<? extends TypeVar<?>> typeClass;

    private final Class<?> valueClass;

    VariableType(Integer value, Class<? extends TypeVar<?>> typeClass, Class<?> valueClass) {
        this.value = value;
        this.typeClass = typeClass;
        this.valueClass = valueClass;
    }

    @JsonCreator
    public static VariableType fromValue(Integer value) {
        return BaseValueEnum.fromValue(VariableType.class, value);
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }

    public Class<?> getValueClass() {
        return valueClass;
    }

    public Class<? extends TypeVar<?>> getTypeClass() {
        return typeClass;
    }

    /**
     * Create an instance of the type class.
     * <p>
     * Use <code>TypeVar.set(TypeVarId, ItemCollection, Variable, T)</code>
     * to set all values of the instance like a constructor.
     * </p>
     */
    public TypeVar<?> getInstance() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        return typeClass.getConstructor().newInstance();
    }
}
