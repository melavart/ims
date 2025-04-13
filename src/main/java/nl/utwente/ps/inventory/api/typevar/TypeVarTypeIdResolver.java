package nl.utwente.ps.inventory.api.typevar;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.DatabindContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.jsontype.impl.TypeIdResolverBase;
import com.fasterxml.jackson.databind.type.TypeFactory;

/**
 * Helper class for Jackson to properly parse the different type vars provided by JSON requests of the front end
 */
public class TypeVarTypeIdResolver extends TypeIdResolverBase {

    @Override
    public String idFromValue(Object value) {
        if (value instanceof TypeVarDTO<?> typeVar) return String.valueOf(typeVar.getType());
        throw new IllegalArgumentException("Unknown subclass: " + value.getClass());
    }

    @Override
    public String idFromValueAndType(Object value, Class<?> suggestedType) {
        return idFromValue(value);
    }

    @Override
    public JsonTypeInfo.Id getMechanism() {
        return JsonTypeInfo.Id.CUSTOM;
    }

    @Override
    public JavaType typeFromId(DatabindContext context, String id) {
        TypeFactory typeFactory = context.getTypeFactory();
        switch (id) {
            case "0":
                return typeFactory.constructSpecializedType(typeFactory.constructType(TypeVarDTO.class), BoolVarDTO.class);
            case "1":
                return typeFactory.constructSpecializedType(typeFactory.constructType(TypeVarDTO.class), IntVarDTO.class);
            case "2":
                return typeFactory.constructSpecializedType(typeFactory.constructType(TypeVarDTO.class), DoubleVarDTO.class);
            case "3":
                return typeFactory.constructSpecializedType(typeFactory.constructType(TypeVarDTO.class), StringVarDTO.class);
            default:
                throw new IllegalArgumentException("Unknown type ID: " + id);
        }
    }
}
