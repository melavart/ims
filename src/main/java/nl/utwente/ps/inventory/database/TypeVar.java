package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;


@Setter
@Getter
@EqualsAndHashCode
@ToString
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@AllArgsConstructor
@NoArgsConstructor
public abstract class TypeVar<T> {

    @EmbeddedId
    private TypeVarId id;

    @MapsId("itemId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    @JsonBackReference
    private ItemCollection item;

    @MapsId("variableId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variable_id", nullable = false)
    @JsonBackReference
    private Variable variable;

    public abstract T getValue();

    public abstract void setValue(T value);

    /**
     * Set all values.
     * <p>
     * Can be used for creating instances using <code>VariableType</code>
     * </p>
     */
    public abstract void set(TypeVarId id, ItemCollection item, Variable variable, T value);
}
