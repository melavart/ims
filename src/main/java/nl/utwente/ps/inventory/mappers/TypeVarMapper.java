package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.exception.InvalidTypeVarException;
import nl.utwente.ps.inventory.api.typevar.*;
import nl.utwente.ps.inventory.database.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TypeVarMapper {

    TypeVarId typeVarIdToEntity(TypeVarIdDTO typeVarId);

    TypeVarIdDTO typeVarIdToDTO(TypeVarId typeVarId);

    default TypeVar<?> typeVarToEntity(TypeVarDTO<?> typeVarDTO) {
        if (typeVarDTO instanceof BoolVarDTO
                || typeVarDTO instanceof IntVarDTO
                || typeVarDTO instanceof DoubleVarDTO
                || typeVarDTO instanceof StringVarDTO) {
            return typeVarToEntity(typeVarDTO);
        }

        throw new InvalidTypeVarException("TypeVarDTO " + typeVarDTO.getClass() + " is not supported");
    }

    default TypeVarDTO<?> typeVarToDTO(TypeVar<?> typeVar) {
        if (typeVar instanceof BoolVar
                || typeVar instanceof IntVar
                || typeVar instanceof DoubleVar
                || typeVar instanceof StringVar) {
            return typeVarToDTO(typeVar);
        }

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

}
