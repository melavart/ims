package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.api.exception.VariableNotFoundException;
import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.mappers.VariableMapper;
import nl.utwente.ps.inventory.repository.VariableRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class VariableService {
    private final VariableRepository variableRepository;
    private final VariableMapper variableMapper;

    public VariableService(VariableRepository variableRepository, VariableMapper variableMapper) {
        this.variableRepository = variableRepository;
        this.variableMapper = variableMapper;
    }

    public VariableDTO getVariableById(Integer id) {
        Optional<Variable> variable = variableRepository.findById(id);
        return variableMapper.variableToVariableDTO(variable.orElseThrow(() -> new VariableNotFoundException(id)));
    }
}
