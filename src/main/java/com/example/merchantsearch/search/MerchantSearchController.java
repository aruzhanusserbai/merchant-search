package com.example.merchantsearch.search;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MerchantSearchController {
    private final MerchantSearchService searchService;

    @GetMapping("/merchants/search")
    public List<MerchantDocument> search(MerchantSearchRequest request){
        return searchService.search(request);
    }
}
