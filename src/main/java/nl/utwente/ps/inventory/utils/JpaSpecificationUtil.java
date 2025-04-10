package nl.utwente.ps.inventory.utils;

import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemCollectionType;
import org.springframework.data.jpa.domain.Specification;

public class JpaSpecificationUtil {
    public static Specification<ItemCollection> nameContains(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) return null;
            query.distinct(true);
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    public Specification<ItemCollection> typeEquals(ItemCollectionType type) {
        return (root, query, cb) -> {
            if (type == null) return null;
            return cb.equal(root.get("type"),  type);
        };
    }

    public Specification<ItemCollection> vendorContains(String vendor) {
        return (root, query, cb) -> {
            if (vendor == null || vendor.isBlank()) return null;
            return cb.equal(cb.lower(root.get("vendor")), "%" + vendor.toLowerCase() + "%");
        };
    }

    public Specification<ItemCollection> roomContains(String room) {
        return (root, query, cb) -> {
            if (room == null || room.isBlank()) return null;
            return cb.equal(cb.lower(root.get("room")), "%" + room.toLowerCase() + "%");
        };
    }
}
