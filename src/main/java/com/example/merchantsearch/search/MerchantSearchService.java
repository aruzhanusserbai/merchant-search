package com.example.merchantsearch.search;

import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantSearchService {
    private final ElasticsearchOperations elasticsearchOperations;


    private NativeQuery buildQuery(MerchantSearchRequest r) {
        return NativeQuery.builder()
                .withQuery(w -> w
                        .bool(b -> {
                            if (r.text() != null && !r.text().isBlank()) {
                                b.must(m -> m
                                        .multiMatch(n -> n
                                                .fields("name", "address")
                                                .query(r.text())
                                                .fuzziness("AUTO")));
                            }

                            if (r.city() != null && !r.city().isBlank()) {
                                b.filter(f -> f
                                        .term(t -> t
                                                .field("city")
                                                .value(r.city())));
                            }
                            return b;
                        }))
                .build();
    }

    public List<MerchantDocument> search(MerchantSearchRequest request) {
        return elasticsearchOperations
                .search(buildQuery(request), MerchantDocument.class)
                .stream().map(SearchHit::getContent).toList();
    }
}
