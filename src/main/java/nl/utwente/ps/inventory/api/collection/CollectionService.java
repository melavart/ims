package nl.utwente.ps.inventory.api.collection;

import java.util.*;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import org.springframework.stereotype.Service;

@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final CollectionMapper mapper;

    public CollectionService(CollectionRepository collectionRepository, CollectionMapper mapper){
        this.collectionRepository = collectionRepository;
        this.mapper = mapper;
    }
    public List<CollectionDTO> getAll() {
        return mapper.toDTOList(collectionRepository.findAll());
    }

    public Optional<ItemCollection> getCollectionById(){
        return Optional.empty();
    }

    public CollectionDTO createCollection(CollectionDTO collection){
        ItemCollection newCollection = mapper.toEntity(collection);
        //TODO check if the collection exists already
        return mapper.toDTO(collectionRepository.save(newCollection));
    }


}
