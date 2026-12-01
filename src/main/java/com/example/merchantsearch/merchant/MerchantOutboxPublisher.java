package com.example.merchantsearch.merchant;

import com.example.merchantsearch.search.MerchantDocument;
import com.example.merchantsearch.search.MerchantDocumentMapper;
import com.example.merchantsearch.search.MerchantSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Component
public class MerchantOutboxPublisher {
    private final MerchantOutboxRepository outboxRepository;
    private final MerchantLocationRepository locationRepository;
    private final MerchantSearchRepository searchRepository;
    private static final int BATCH_SIZE = 50;
    private final MerchantDocumentMapper mapper;

    @Scheduled(fixedDelay = 5, timeUnit = TimeUnit.SECONDS)
    @Transactional
    public void publish() {
        List<OutboxEntry> batch = outboxRepository.lockBatch(BATCH_SIZE);
        if (batch.isEmpty()) return;

        List<String> bins = batch.stream().map(OutboxEntry::bin).distinct().toList();
        List<MerchantDocument> docs = locationRepository.findAllByBinIn(bins).stream()
                .map(mapper::toDocument)
                .toList();

        searchRepository.saveAll(docs);
        outboxRepository.markProcessed(batch.stream().map(OutboxEntry::id).toList());
    }
}
