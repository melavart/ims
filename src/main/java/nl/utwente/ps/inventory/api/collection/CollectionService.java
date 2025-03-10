package nl.utwente.ps.inventory.api.collection;

import java.util.*;
import java.util.stream.Collectors;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import org.springframework.stereotype.Service;

@Service
public class CollectionsService {

    private final CollectionRepository collectionRepository;
    private final CollectionMapper mapper;

    public CollectionsService(CollectionRepository collectionRepository, CollectionMapper mapper){
        this.collectionRepository = collectionRepository;
        this.mapper = mapper;
    }
    public List<CollectionDTO> getAll() {
        return collectionRepository.findAll().stream().map(this::conver tToDTO).collect(
                Collectors.toList());
    }

    public Optional<ItemCollection> getCollectionById(){
        return Optional.empty();
    }

    public CollectionDTO createCollection(CollectionDTO collection){
        ItemCollection newCollection =mapper.toEntity(collection);
        if (collectionRepository.findById(newCollection.getId()).isPresent()) {
            throw new CollectionAlreadyExistsException
        }
        Set<ItemCollection> items = new HashSet<>();

    }


}
