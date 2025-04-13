package nl.utwente.ps.inventory.api.filtering;


import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class FilterVarDTO {
    private String name;
    private Object value;
}
