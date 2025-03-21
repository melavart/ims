package nl.utwente.ps.inventory.api.email;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.*;
import org.springframework.boot.configurationprocessor.json.JSONException;
import org.springframework.boot.configurationprocessor.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class TemplateEmailDTO extends BaseEmailDTO {


    private String template = "default";

    private Map<String, Object> variables = new HashMap<>();

    public TemplateEmailDTO(@NonNull String to, @NonNull String subject) {
        super(to, subject);
    }

    public TemplateEmailDTO(@NonNull String to, @NonNull String subject, String template, Map<String, Object> variables) {
        super(to, subject);
        this.template = template;
        this.variables = variables;
    }

}
