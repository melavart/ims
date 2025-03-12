package nl.utwente.ps.inventory.api.typevar;

import nl.utwente.ps.inventory.database.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TypeVarMapper {

    TypeVarId typeVarIdToEntity(TypeVarIdDTO typeVarId);

    TypeVarIdDTO typeVarIdToDTO(TypeVarId typeVarId);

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
