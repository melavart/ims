package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.function.Supplier;

/**
 * Variable types used for categories and item collections
 */
public enum VariableType implements BaseValueEnum {


    BOOL(0, BoolVar::new, Boolean.class),
    INT(1, IntVar::new, Integer.class),
    DOUBLE(2, DoubleVar::new, Double.class),
    STRING(3, StringVar::new, String.class);

    private final Integer value;

    private final Supplier<? extends TypeVar<?>> constructor;

    private final Class<?> valueClass;

    VariableType(Integer value, Supplier<? extends TypeVar<?>> constructor, Class<?> valueClass) {
        this.value = value;
        this.constructor = constructor;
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

    /**
     * Create an instance of the type class.
     * <p>
     * Use <code>TypeVar.set(TypeVarId, ItemCollection, Variable, T)</code>
     * to set all values of the instance like a constructor.
     * </p>
     */
    public TypeVar<?> getInstance() {
        return constructor.get();
    }

    /**
     * Validate the object with the variable type.
     *
     * @param obj the object to validate
     * @return if the <code>obj</code> is an instance of <code>valueClass</code>
     */
    public boolean isValidValue(Object obj) {
        return valueClass.isInstance(obj);
    }

    @Override
    public String toString() {
        return name() + "(" + value + ")";
    }
}
