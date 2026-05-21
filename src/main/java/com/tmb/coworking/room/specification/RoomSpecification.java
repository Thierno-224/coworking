package com.tmb.coworking.room.specification;

import com.tmb.coworking.room.RoomEntity;
import org.springframework.data.jpa.domain.Specification;

public class RoomSpecification {
    public static Specification<RoomEntity> hasMinPrice(Double minPrice) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("pricePerMinutes"), minPrice);
    }

    public static Specification<RoomEntity> hasMaxPrice(Double maxPrice) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("pricePerMinutes"), maxPrice);
    }
}
