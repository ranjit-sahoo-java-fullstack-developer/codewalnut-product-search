package com.example.catalog;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final MongoTemplate mongo;

    public SearchService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public SearchResponse search(SearchParams params) {
        Criteria criteria = Criteria.where("active").is(true);
        if (!params.prefix().isEmpty()) {
            // Literal prefix as a range scan: [prefix, prefix + U+FFFF). No regex, so user input is never a pattern.
            criteria = criteria.and("nameKey").gte(params.prefix()).lt(params.prefix() + "\uffff");
        }
        if (params.category() != null) {
            criteria = criteria.and("category").is(params.category());
        }

        long total = mongo.count(new Query(criteria), Product.class);

        Query pageQuery = new Query(criteria)
            .with(Sort.by(Sort.Order.asc("nameKey"), Sort.Order.asc("id")))
            .skip((long) params.page() * params.size())
            .limit(params.size());
        List<ProductDto> items = mongo.find(pageQuery, Product.class).stream().map(ProductDto::from).toList();

        int totalPages = (int) Math.ceil(total / (double) params.size());
        return new SearchResponse(items, params.page(), params.size(), total, totalPages);
    }
}
