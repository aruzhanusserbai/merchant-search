package com.example.merchantsearch.search;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.*;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.time.Instant;


@Document(indexName = "merchants")
@Getter
@Setter
public class MerchantDocument {
    @Id
    private String id;

    @Field(type = FieldType.Keyword)
    private String bin;

    @MultiField(mainField = @Field(type = FieldType.Text),
            otherFields = @InnerField(suffix = "keyword", type = FieldType.Keyword))
    private String name;

    @Field(type = FieldType.Keyword)
    private String city;

    @Field(type = FieldType.Text, analyzer = "russian")
    private String address;

    @GeoPointField
    private GeoPoint location;

    @Field(type = FieldType.Date)
    private Instant updated_at;
}
