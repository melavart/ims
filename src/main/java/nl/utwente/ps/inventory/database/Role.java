package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.Set;

@Setter
@Getter
@EqualsAndHashCode
@Entity
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @ColumnDefault("0")
    @Column(name = "permissions", nullable = false)
    private Integer permissions;


    public Role() {
    }

    public Role(Integer id, String name, Integer permissions) {
        this.id = id;
        this.name = name;
        this.permissions = permissions;
    }


}