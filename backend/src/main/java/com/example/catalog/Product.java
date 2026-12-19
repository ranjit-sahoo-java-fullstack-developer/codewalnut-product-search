package com.example.catalog;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

/** Index 1 serves q-only searches; index 2 serves q + category. Both end in _id for the sort tie-breaker. */
@Document("products")
@CompoundIndexes({
    @CompoundIndex(name = "active_nameKey_id", def = "{'active': 1, 'nameKey': 1, '_id': 1}"),
    @CompoundIndex(name = "active_category_nameKey_id", def = "{'active': 1, 'category': 1, 'nameKey': 1, '_id': 1}")
})
public record Product(@Id String id, String name, String nameKey, Category category, int priceCents, boolean active) {
}
