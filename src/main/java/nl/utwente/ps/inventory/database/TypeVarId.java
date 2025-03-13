package nl.utwente.ps.inventory.database;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serial;
import java.util.Objects;

@Setter
@Getter
@Embeddable
public class TypeVarId implements java.io.Serializable {
    @Serial
    private static final long serialVersionUID = 4492082649813771596L;

    @Column(name = "item_id", nullable = false)
    private Integer itemId;

    @Column(name = "variable_id", nullable = false)
    private Integer variableId;

    public TypeVarId() {
    }

    public TypeVarId(Integer itemId, Integer variableId) {
        this.itemId = itemId;
        this.variableId = variableId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        TypeVarId entity = (TypeVarId) o;
        return Objects.equals(this.itemId, entity.itemId) &&
                Objects.equals(this.variableId, entity.variableId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId, variableId);
    }

}