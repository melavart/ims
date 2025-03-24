package nl.utwente.ps.inventory.api.email;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import nl.utwente.ps.inventory.api.user.UserDTO;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class TemplateEmailDTO extends BaseEmailDTO {


    private String template = "default";

    private Map<String, Object> variables = new HashMap<>();

    public TemplateEmailDTO(@NonNull Integer userId, @NonNull String subject) {
        super(userId, subject);
    }

    public TemplateEmailDTO(@NonNull Integer userId, @NonNull String subject, String template, Map<String, Object> variables) {
        super(userId, subject);
        this.template = template;
        this.variables = variables;
    }

}
