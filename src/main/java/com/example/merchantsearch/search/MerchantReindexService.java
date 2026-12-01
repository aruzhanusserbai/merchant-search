package com.example.merchantsearch.search;

import com.example.merchantsearch.merchant.MerchantLocation;
import com.example.merchantsearch.merchant.MerchantLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantReindexService {
    private final MerchantLocationRepository locationRepository;
    private final MerchantSearchRepository searchRepository;
    private final MerchantDocumentMapper documentMapper;



    public int reindexAll(){
        List<MerchantLocation> rows = locationRepository.findAll();
        List<MerchantDocument> documents = new ArrayList<>();
        for(MerchantLocation row:rows){
            MerchantDocument doc = documentMapper.toDocument(row);
            documents.add(doc);
        }
        searchRepository.saveAll(documents);
        return documents.size();
    }
}
