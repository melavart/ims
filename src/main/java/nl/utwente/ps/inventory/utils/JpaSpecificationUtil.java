package nl.utwente.ps.inventory.utils;

import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemCollectionType;
import org.springframework.data.jpa.domain.Specification;

public class JpaSpecificationUtil {
    public static Specification<ItemCollection> nameContains(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) return null;
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<ItemCollection> typeEquals(ItemCollectionType type) {
        return (root, query, cb) -> {
            if (type == null) return null;
            return cb.equal(root.get("type"), type);
        };
    }

    public static Specification<ItemCollection> vendorContains(String vendor) {
        return (root, query, cb) -> {
            if (vendor == null || vendor.isBlank()) return null;
            return cb.like(cb.lower(root.get("vendor")), "%" + vendor.toLowerCase() + "%");
        };
    }

    public static Specification<ItemCollection> roomContains(String room) {
        return (root, query, cb) -> {
            if (room == null || room.isBlank()) return null;
            return cb.like(cb.lower(root.get("room")), "%" + room.toLowerCase() + "%");
        };
    }

    public static Specification<ItemCollection> positionContains(String position) {
        return (root, query, cb) -> {
            if (position == null || position.isBlank()) return null;
            return cb.like(cb.lower(root.get("position")), "%" + position.toLowerCase() + "%");
        };
    }

    public static Specification<ItemCollection> descriptionContains(String description) {
        return (root, query, cb) -> {
            if (description == null || description.isBlank()) return null;
            return cb.like(cb.lower(root.get("description").as(String.class)), "%" + description.toLowerCase() + "%");
        };
    }

    public static Specification<ItemCollection> availableItems(Integer availableItems) {
        return (root, query, cb) -> {
            if (availableItems == null) return null;
            return cb.greaterThan(root.get("availableQuantity"), availableItems);
        };
    }

    public static Specification<ItemCollection> projectNameContains(String projectName) {
        return (root, query, cb) -> {
            if (projectName == null || projectName.isBlank()) return null;
            return cb.like(cb.lower(root.get("projectId").get("name")), "%" + projectName.toLowerCase() + "%");
        };
    }
}
