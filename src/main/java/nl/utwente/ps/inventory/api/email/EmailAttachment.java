package nl.utwente.ps.inventory.api.email;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.core.io.InputStreamSource;

@Getter
@Setter
@AllArgsConstructor
public class EmailAttachment {
    private String name;
    private InputStreamSource attachment;
    private String contentType;
}
