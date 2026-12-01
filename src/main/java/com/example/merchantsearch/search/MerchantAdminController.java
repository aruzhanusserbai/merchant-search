package com.example.merchantsearch.search;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MerchantAdminController {
    private final MerchantReindexService reindexService;

    @PostMapping("/admin/merchants/reindex")
    public ReindexResult reindex(){
        return new ReindexResult(reindexService.reindexAll());
    }
}
