package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.exception.InvalidTypeVarException;
import nl.utwente.ps.inventory.api.typevar.*;
import nl.utwente.ps.inventory.database.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TypeVarMapper {

    TypeVarId typeVarIdToEntity(TypeVarIdDTO typeVarId);

    TypeVarIdDTO typeVarIdToDTO(TypeVarId typeVarId);

    /**
     * Map a TypeVar DTO set to a TypeVar Entity set
     */
    default List<TypeVar<?>> generalTypeVarSetToEntity(List<TypeVarDTO<?>> dtoList) {
        return dtoList.stream()
                .map(this::generalTypeVarToEntity)
                .collect(Collectors.toList());
    }

    /**
     * Map a TypeVar Entity set to a TypeVar DTO set
     */
    default List<TypeVarDTO<?>> generalTypeVarListToDTO(List<TypeVar<?>> entityList) {
        return entityList.stream()
                .map(this::generalTypeVarToDTO)
                .collect(Collectors.toList());
    }


    /**
     * Map any type var DTO to its corresponding Entity
     */
    default TypeVar<?> generalTypeVarToEntity(TypeVarDTO<?> typeVarDTO) {

        if (typeVarDTO instanceof BoolVarDTO boolVarDTO) return typeVarToEntity(boolVarDTO);
        if (typeVarDTO instanceof IntVarDTO intVarDTO) return typeVarToEntity(intVarDTO);
        if (typeVarDTO instanceof DoubleVarDTO doubleVarDTO) return typeVarToEntity(doubleVarDTO);
        if (typeVarDTO instanceof StringVarDTO stringVarDTO) return typeVarToEntity(stringVarDTO);

        throw new InvalidTypeVarException("TypeVarDTO " + typeVarDTO.getClass() + " is not supported");
    }

    /**
     * Map any type var Entity to its corresponding DTO
     */
    default TypeVarDTO<?> generalTypeVarToDTO(TypeVar<?> typeVar) {
        if (typeVar instanceof BoolVar boolVar) return typeVarToDTO(boolVar);
        if (typeVar instanceof IntVar intVar) return typeVarToDTO(intVar);
        if (typeVar instanceof DoubleVar doubleVar) return typeVarToDTO(doubleVar);
        if (typeVar instanceof StringVar stringVar) return typeVarToDTO(stringVar);

        throw new InvalidTypeVarException("TypeVar " + typeVar.getClass() + " is not supported");
    }

    @Mapping(source = "id.itemId", target = "item.id")
    @Mapping(source = "id.variableId", target = "variable.id")
    BoolVar typeVarToEntity(BoolVarDTO boolVarDTO);

    @Mapping(source = "id.itemId", target = "item.id")
    @Mapping(source = "id.variableId", target = "variable.id")
    IntVar typeVarToEntity(IntVarDTO intVarDTO);

    @Mapping(source = "id.itemId", target = "item.id")
    @Mapping(source = "id.variableId", target = "variable.id")
    DoubleVar typeVarToEntity(DoubleVarDTO doubleVarDTO);

    @Mapping(source = "id.itemId", target = "item.id")
    @Mapping(source = "id.variableId", target = "variable.id")
    StringVar typeVarToEntity(StringVarDTO stringVarDTO);


    @Mapping(source = "item.id", target = "id.itemId")
    @Mapping(source = "variable.id", target = "id.variableId")
    BoolVarDTO typeVarToDTO(BoolVar boolVar);


    @Mapping(source = "item.id", target = "id.itemId")
    @Mapping(source = "variable.id", target = "id.variableId")
    IntVarDTO typeVarToDTO(IntVar intVar);


    @Mapping(source = "item.id", target = "id.itemId")
    @Mapping(source = "variable.id", target = "id.variableId")
    DoubleVarDTO typeVarToDTO(DoubleVar doubleVar);


    @Mapping(source = "item.id", target = "id.itemId")
    @Mapping(source = "variable.id", target = "id.variableId")
    StringVarDTO typeVarToDTO(StringVar stringVar);

    @Mapping(source = "item.id", target = "id.itemId")
    @Mapping(source = "variable.id", target = "id.variableId")
    List<BoolVarDTO> boolTypeVarListToDTO(List<BoolVar> boolVar);

    @Mapping(source = "item.id", target = "id.itemId")
    @Mapping(source = "variable.id", target = "id.variableId")
    List<IntVarDTO> intTypeVarListToDTO(List<IntVar> intVar);

    @Mapping(source = "item.id", target = "id.itemId")
    @Mapping(source = "variable.id", target = "id.variableId")
    List<DoubleVarDTO> doubleTypeVarListToDTO(List<DoubleVar> boolVar);

    @Mapping(source = "item.id", target = "id.itemId")
    @Mapping(source = "variable.id", target = "id.variableId")
    List<StringVarDTO> stringTypeVarListToDTO(List<StringVar> stringVar);

}
