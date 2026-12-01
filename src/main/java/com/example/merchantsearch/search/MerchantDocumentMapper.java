package com.example.merchantsearch.search;

import com.example.merchantsearch.merchant.MerchantLocation;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Component;

@Component
public class MerchantDocumentMapper {
    public MerchantDocument toDocument(MerchantLocation row){
        MerchantDocument doc = new MerchantDocument();
        doc.setId(row.getBin());
        doc.setBin(row.getBin());
        doc.setAddress(row.getAddress());
        doc.setCity(row.getCity());
        doc.setName(row.getName());
        doc.setLocation(new GeoPoint(row.getLatitude(), row.getLongitude()));
        doc.setUpdated_at(row.getUpdatedAt());

        return doc;
    }
}
