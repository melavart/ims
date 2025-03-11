package nl.utwente.ps.inventory.api.category;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;


@Setter
@Getter
public class CategoryDTO extends BaseCategoryDTO {

    private List<VariableDTO> variables = new ArrayList<>();

}
