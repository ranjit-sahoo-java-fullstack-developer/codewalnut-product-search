package com.example.catalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

/** Seeds 50,000 generated rows + 7 fixtures (50,007 total) when the collection is empty. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final MongoTemplate mongo;

    public DataSeeder(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public void run(String... args) {
        if (mongo.count(new org.springframework.data.mongodb.core.query.Query(), Product.class) > 0) {
            return;
        }
        List<Product> batch = new ArrayList<>();
        Category[] cats = Category.values();
        for (int i = 1; i <= 50_000; i++) {
            String name = "Item " + String.format("%05d", i);
            batch.add(new Product("ITEM-" + String.format("%05d", i), name, name.toLowerCase(Locale.ROOT),
                cats[i % cats.length], 500 + (i % 997) * 10, true));
            if (batch.size() == 5_000) {
                mongo.insert(batch, Product.class);
                batch.clear();
            }
        }
        mongo.insert(batch, Product.class);
        mongo.insert(fixtures(), Product.class);
    }

    static List<Product> fixtures() {
        return List.of(
            fixture("FIX-001", "Alpha Drill", Category.TOOLS, 10000, true),
            fixture("FIX-002", "Alpha Drill", Category.TOOLS, 12000, true),
            fixture("FIX-003", "Alpha Driver", Category.TOOLS, 3500, true),
            fixture("FIX-004", "Alpha Hidden", Category.TOOLS, 999, false),
            fixture("FIX-005", "A+B Adapter", Category.ELECTRONICS, 1500, true),
            fixture("FIX-006", "AB Adapter", Category.ELECTRONICS, 1400, true),
            fixture("FIX-007", "Alpha Notebook", Category.OFFICE, 450, true));
    }

    static Product fixture(String id, String name, Category c, int price, boolean active) {
        return new Product(id, name, name.toLowerCase(Locale.ROOT), c, price, active);
    }
}
