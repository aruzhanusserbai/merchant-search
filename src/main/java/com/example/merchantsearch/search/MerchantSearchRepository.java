package com.example.merchantsearch.search;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface MerchantSearchRepository extends ElasticsearchRepository<MerchantDocument, String> {

}
