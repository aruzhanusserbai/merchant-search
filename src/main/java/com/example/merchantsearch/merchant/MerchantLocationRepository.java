package com.example.merchantsearch.merchant;

import com.example.merchantsearch.search.MerchantDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MerchantLocationRepository extends JpaRepository<MerchantLocation, Long> {
    Optional<MerchantLocation> findByBin(String bin);

    List<MerchantLocation> findAllByBinIn(Collection<String> bins);
}
