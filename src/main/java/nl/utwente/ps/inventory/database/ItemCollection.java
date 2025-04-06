package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Setter
@Getter
@ToString
@EqualsAndHashCode
@Entity
@Table(name = "ItemCollection")
@AllArgsConstructor
@NoArgsConstructor
public class ItemCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    @JsonBackReference
    private Category category;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "type", nullable = false)
    private ItemCollectionType type;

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

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

}