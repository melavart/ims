package nl.utwente.ps.inventory.specification;

import jakarta.persistence.criteria.Predicate;
import nl.utwente.ps.inventory.database.Variable;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class VariableSpecification {

    private VariableSpecification() {
    }

    /**
     * Filter variables by their name or category.
     *
     * @param categoryId    the category ID
     * @param variableName  the variable name
     * @param caseSensitive if the filter should be case-sensitive
     * @return the filter specification
     */
    public static Specification<Variable> filterBy(Integer categoryId, String variableName, boolean caseSensitive) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }
            if (variableName != null) {
                if (caseSensitive) {
                    predicates.add(criteriaBuilder.equal(root.get("name"), variableName.toLowerCase()));
                } else {
                    // make root name and variable name lowercase
                    predicates.add(criteriaBuilder.equal(
                            criteriaBuilder.lower(root.get("name")),
                            variableName.toLowerCase()
                    ));
                }


            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Filter variables by their name or category.
     * <p>
     * Name is case-sensitive
     * </p>
     *
     * @param categoryId   the category ID
     * @param variableName the variable name
     * @return the filter specification
     */
    public static Specification<Variable> filterBy(Integer categoryId, String variableName) {
        return filterBy(categoryId, variableName, true);
    }
}
