package nl.utwente.ps.inventory.api.typevar;

import nl.utwente.ps.inventory.database.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TypeVarMapper {

    TypeVarId typeVarIdToEntity(TypeVarIdDTO typeVarId);
    TypeVarIdDTO typeVarIdToDTO(TypeVarId typeVarId);


    @Mapping(source = "id.itemId", target = "item.id")
    BoolVar typeVarToEntity(BoolVarDTO boolVarDTO);
    IntVar typeVarToEntity(IntVarDTO intVarDTO);
    DoubleVar typeVarToEntity(DoubleVarDTO doubleVarDTO);
    StringVar typeVarToEntity(StringVarDTO stringVarDTO);

    BoolVarDTO typeVarToDTO(BoolVar boolVar);
    IntVarDTO typeVarToDTO(IntVar intVar);
    DoubleVarDTO typeVarToDTO(DoubleVar doubleVar);
    StringVarDTO typeVarToDTO(StringVar stringVar);

}
