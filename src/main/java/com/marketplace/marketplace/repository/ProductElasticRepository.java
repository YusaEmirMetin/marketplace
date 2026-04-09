package com.marketplace.marketplace.repository;

import com.marketplace.marketplace.document.ProductDocument;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface ProductElasticRepository extends ElasticsearchRepository<ProductDocument, String> {

    // Native ES sorgusu: hem 'name' hem 'description' alanında kelimeyi ara (multi_match)
    @Query("""
            {
              "bool": {
                "must": [
                  {
                    "multi_match": {
                      "query": "?0",
                      "fields": ["name", "description"],
                      "fuzziness": "AUTO"
                    }
                  }
                ]
              }
            }
            """)
    List<ProductDocument> searchByKeyword(String keyword);

    // Kategori ve fiyat aralığına göre filtreleme yapan gelişmiş sorgu
    @Query("""
            {
              "bool": {
                "must": [
                   { "match": { "category": "?0" } }
                ],
                "filter": [
                   { "range": { "price": { "gte": ?1, "lte": ?2 } } }
                ]
              }
            }
            """)
    List<ProductDocument> findByCategoryAndPriceBetween(String category, double minPrice, double maxPrice);
}
