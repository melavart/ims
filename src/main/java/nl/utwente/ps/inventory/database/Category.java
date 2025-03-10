package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "Category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<Variable> variables;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<ItemCollection> itemCollections;

    public Category(Integer id, String name, Set<Variable> variables, Set<ItemCollection> itemCollections) {
        this.id = id;
        this.name = name;
        this.variables = variables;
        this.itemCollections = itemCollections;
    }

    public Category() {
    }

    public Set<ItemCollection> getItemCollections() {
        return itemCollections;
    }

    public void setItemCollections(Set<ItemCollection> itemCollections) {
        this.itemCollections = itemCollections;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Variable> getVariables() {
        return variables;
    }

    public void setVariables(Set<Variable> variables) {
        this.variables = variables;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Category category)) return false;
        return Objects.equals(id, category.id) && Objects.equals(name, category.name) && Objects.equals(variables, category.variables) && Objects.equals(itemCollections, category.itemCollections);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, variables, itemCollections);
    }
}