package nl.utwente.ps.inventory.database;

/**
 * Interface for all enums which need an Integer state value, e.g. VariableType, Item.State, etc
 */
public interface BaseValueEnum {

    /**
     * Get the Enum value from the given integer value
     */
    static <E extends Enum<E> & BaseValueEnum> E fromValue(Class<E> enumClass, Integer value) {
        for (E enumConstant : enumClass.getEnumConstants()) {
            if (enumConstant.getValue().equals(value)) {
                return enumConstant;
            }
        }
        throw new IllegalArgumentException("Unknown value: " + value);
    }

    Integer getValue();
}
