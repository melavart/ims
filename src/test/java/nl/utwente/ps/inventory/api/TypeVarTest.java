package nl.utwente.ps.inventory.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bytebuddy.utility.RandomString;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.typevar.*;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.repository.CategoryRepository;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import nl.utwente.ps.inventory.repository.VariableRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Random;
import java.util.UUID;

import static java.lang.Math.abs;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class TypeVarTest {


    @Autowired
    private ObjectMapper objectMapper;  // For converting objects to JSON

    @Autowired
    private TypeVarMapper typeVarMapper;

    @Autowired
    private TypeVarService typeVarService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CollectionService collectionService;


    @Test
    void testSerialization() throws JsonProcessingException {
        TypeVarDTO<?> typeVar;
        String json;
        Random r = new Random();

        // test serialization of all types
        typeVar = new BoolVarDTO(r.nextBoolean());
        json = String.format("""
                {
                    "type": 0,
                    "value": %s
                }
                """, typeVar.getValue());
        assertEquals(typeVar, objectMapper.readValue(json, TypeVarDTO.class));
        assertEquals(typeVar, objectMapper.readValue(objectMapper.writeValueAsString(typeVar), TypeVarDTO.class));

        typeVar = new IntVarDTO(r.nextInt());
        json = String.format("""
                {
                    "type": 1,
                    "value": %s
                }
                """, typeVar.getValue());
        assertEquals(typeVar, objectMapper.readValue(json, TypeVarDTO.class));
        assertEquals(typeVar, objectMapper.readValue(objectMapper.writeValueAsString(typeVar), TypeVarDTO.class));

        typeVar = new DoubleVarDTO(r.nextDouble());
        json = String.format("""
                {
                    "type": 2,
                    "value": %s
                }
                """, typeVar.getValue());
        assertEquals(typeVar, objectMapper.readValue(json, TypeVarDTO.class));
        assertEquals(typeVar, objectMapper.readValue(objectMapper.writeValueAsString(typeVar), TypeVarDTO.class));

        typeVar = new StringVarDTO(RandomString.make());
        json = String.format("""
                {
                    "type": 3,
                    "value": "%s"
                }
                """, typeVar.getValue());
        assertEquals(typeVar, objectMapper.readValue(json, TypeVarDTO.class));
        assertEquals(typeVar, objectMapper.readValue(objectMapper.writeValueAsString(typeVar), TypeVarDTO.class));

        // test serialization of a type with ID
        TypeVarIdDTO id = new TypeVarIdDTO(r.nextInt(), r.nextInt());
        typeVar = new BoolVarDTO(id, r.nextBoolean());
        json = String.format("""
                {
                    "type": 0,
                    "value": %s,
                    "id": {
                        "itemId": %s,
                        "variableId": %s
                    }
                }
                """, typeVar.getValue(), typeVar.getId().getItemId(), typeVar.getId().getVariableId());
        assertEquals(typeVar, objectMapper.readValue(json, TypeVarDTO.class));
        assertEquals(typeVar, objectMapper.readValue(objectMapper.writeValueAsString(typeVar), TypeVarDTO.class));
    }


    @Test
    void testMapping() {
        Random r = new Random();
        int itemId = r.nextInt();
        int variableId = r.nextInt();

        // test TypeVarId mapping
        TypeVarIdDTO idDTO = new TypeVarIdDTO(itemId, variableId);
        TypeVarId idEntity = new TypeVarId(itemId, variableId);
        assertEquals(idEntity, typeVarMapper.typeVarIdToEntity(idDTO));
        assertEquals(idDTO, typeVarMapper.typeVarIdToDTO(idEntity));

        TypeVarDTO<?> dto;
        TypeVar<?> entity;

        // test all type vars with only a value
        dto = new BoolVarDTO(true);
        entity = new BoolVar(true);
        assertEquals(entity, typeVarMapper.typeVarToEntity((BoolVarDTO) dto));
        assertEquals(dto, typeVarMapper.typeVarToDTO((BoolVar) entity));
        assertEquals(entity, typeVarMapper.generalTypeVarToEntity(dto));
        assertEquals(dto, typeVarMapper.generalTypeVarToDTO(entity));

        dto = new IntVarDTO(r.nextInt());
        entity = new IntVar((Integer) dto.getValue());
        assertEquals(entity, typeVarMapper.typeVarToEntity((IntVarDTO) dto));
        assertEquals(dto, typeVarMapper.typeVarToDTO((IntVar) entity));
        assertEquals(entity, typeVarMapper.generalTypeVarToEntity(dto));
        assertEquals(dto, typeVarMapper.generalTypeVarToDTO(entity));

        dto = new DoubleVarDTO(r.nextDouble());
        entity = new DoubleVar((Double) dto.getValue());
        assertEquals(entity, typeVarMapper.typeVarToEntity((DoubleVarDTO) dto));
        assertEquals(dto, typeVarMapper.typeVarToDTO((DoubleVar) entity));
        assertEquals(entity, typeVarMapper.generalTypeVarToEntity(dto));
        assertEquals(dto, typeVarMapper.generalTypeVarToDTO(entity));

        dto = new StringVarDTO(RandomString.make());
        entity = new StringVar((String) dto.getValue());
        assertEquals(entity, typeVarMapper.typeVarToEntity((StringVarDTO) dto));
        assertEquals(dto, typeVarMapper.typeVarToDTO((StringVar) entity));
        assertEquals(entity, typeVarMapper.generalTypeVarToEntity(dto));
        assertEquals(dto, typeVarMapper.generalTypeVarToDTO(entity));

        // define item and variables with the ID's
        ItemCollection item = new ItemCollection();
        item.setId(itemId);
        Variable variable = new Variable();
        variable.setId(variableId);

        // test with ID
        dto = new BoolVarDTO(idDTO, r.nextBoolean());
        entity = new BoolVar(idEntity, item, variable, (Boolean) dto.getValue());

        assertEquals(entity, typeVarMapper.typeVarToEntity((BoolVarDTO) dto));
        assertEquals(dto, typeVarMapper.typeVarToDTO((BoolVar) entity));
        assertEquals(entity, typeVarMapper.generalTypeVarToEntity(dto));
        assertEquals(dto, typeVarMapper.generalTypeVarToDTO(entity));
    }

    /**
     * Create a category to use in tests
     * @return a new category
     */
    BaseCategoryDTO createCategory() {
        String name = UUID.randomUUID().toString();
        BaseCategoryDTO category = new BaseCategoryDTO(null, name);

        return categoryService.createCategory(category);
    }


    /**
     * Create an item collection to use in tests
     * @return a new item collection
     */
    CollectionDTO createItemCollection(BaseCategoryDTO category) {
        String name = UUID.randomUUID().toString();
        CollectionDTO collection = new CollectionDTO(name, category, null, ItemCollectionType.BULK, 10, 10, "A Test Collection", "Tester", "Test 5", "Table 1", null);
        return collectionService.createCollection(collection);
    }

    /**
     * Create a variable to use in tests
     * @return a new variable
     */
    VariableDTO createVariable(BaseCategoryDTO category, VariableType type) {
        String name = UUID.randomUUID().toString();
        VariableDTO variable = new VariableDTO(null, name, type);
        return categoryService.addVariable(category, variable);

    }

    @Test
    void testService() {
        BaseCategoryDTO category = createCategory();
        CollectionDTO collection = createItemCollection(category);

        VariableDTO variable = createVariable(category, VariableType.BOOL);

        TypeVarIdDTO valueId = new TypeVarIdDTO(collection.getId(), variable.getId());
        TypeVarDTO<?> value = new BoolVarDTO(true);

        TypeVarDTO<?> result = typeVarService.createTypeVar(collection, variable, value);


        assertEquals(valueId, result.getId());
        assertEquals(value, result.getValue());

    }
}
