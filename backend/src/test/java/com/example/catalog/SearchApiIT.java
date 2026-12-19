package com.example.catalog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Runs against a real MongoDB (needs Docker). */
@SpringBootTest(properties = "app.seed.enabled=false")
@AutoConfigureMockMvc
@Testcontainers
class SearchApiIT {

    @Container
    @ServiceConnection
    static MongoDBContainer mongodb = new MongoDBContainer("mongo:7");

    @Autowired MockMvc mvc;
    @Autowired MongoTemplate mongo;

    @BeforeEach
    void resetFixtures() {
        mongo.remove(new org.springframework.data.mongodb.core.query.Query(), Product.class); // keeps indexes
        mongo.insert(DataSeeder.fixtures(), Product.class);
    }

    @Test
    void prefixSearchWithCategoryExcludesInactiveAndSortsDeterministically() throws Exception {
        mvc.perform(get("/api/products/search").param("q", " ALPHA ").param("category", "TOOLS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(3))
            .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
            .andExpect(jsonPath("$.items[1].id").value("FIX-002"))
            .andExpect(jsonPath("$.items[2].id").value("FIX-003"));
    }

    @Test
    void specialCharactersAreLiteral() throws Exception {
        mvc.perform(get("/api/products/search").param("q", "A+B"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.items[0].id").value("FIX-005"));
        mvc.perform(get("/api/products/search").param("q", ".*"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void paginationIsExactAndOutOfRangePageIsEmpty() throws Exception {
        mvc.perform(get("/api/products/search").param("q", "alpha").param("category", "TOOLS").param("size", "2"))
            .andExpect(jsonPath("$.items.length()").value(2))
            .andExpect(jsonPath("$.total").value(3))
            .andExpect(jsonPath("$.totalPages").value(2));
        mvc.perform(get("/api/products/search").param("q", "alpha").param("category", "TOOLS").param("size", "2").param("page", "1"))
            .andExpect(jsonPath("$.items[0].id").value("FIX-003"));
        mvc.perform(get("/api/products/search").param("q", "alpha").param("category", "TOOLS").param("size", "2").param("page", "2"))
            .andExpect(jsonPath("$.items.length()").value(0))
            .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    void noMatchesGivesZeroTotals() throws Exception {
        mvc.perform(get("/api/products/search").param("q", "zzz"))
            .andExpect(jsonPath("$.total").value(0))
            .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    void invalidInputIs400() throws Exception {
        String[][] bad = {{"category", "TO"}, {"page", "-1"}, {"page", "1001"}, {"size", "0"}, {"size", "101"},
            {"size", "abc"}, {"q", "x".repeat(81)}};
        for (String[] kv : bad) {
            mvc.perform(get("/api/products/search").param(kv[0], kv[1])).andExpect(status().isBadRequest());
        }
    }
}
