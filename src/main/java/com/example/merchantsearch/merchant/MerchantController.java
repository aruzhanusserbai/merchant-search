package com.example.merchantsearch.merchant;


import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
@RestController
public class MerchantController {
    private final MerchantImportService merchantImportService;

    @PostMapping(value = "/admin/merchants/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportReport importCsv(@RequestParam("file") MultipartFile file){
        return merchantImportService.importReport(file);
    }
}
