package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.ColumnDefault;

import java.util.HashSet;
import java.util.Set;

@Getter
@Entity
public class ItemCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    @JsonBackReference
    private Category category;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "type", nullable = false)
    private Integer type;

    @ColumnDefault("0")
    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity;

    @ColumnDefault("0")
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "vendor")
    private String vendor;

    @Column(name = "room")
    private String room;

    @Column(name = "position")
    private String position;

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<TypeVar<?>> variables = new HashSet<>();


    @OneToMany(mappedBy = "itemCollection", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<Item> items = new HashSet<>();

    public ItemCollection() {
    }

    public ItemCollection(Integer id, Category category, String name, Integer type, Integer totalQuantity, Integer availableQuantity, String description, String vendor, String room, String position, Set<TypeVar<?>> variables, Set<Item> items) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.type = type;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.description = description;
        this.vendor = vendor;
        this.room = room;
        this.position = position;
        this.variables = variables;
        this.items = items;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setVariables(Set<TypeVar<?>> variables) {
        this.variables = variables;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public void setItems(Set<Item> items) {
        this.items = items;
    }
}