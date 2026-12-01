package com.example.merchantsearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MerchantSearchApplication {

    public static void main(String[] args) {
        SpringApplication.run(MerchantSearchApplication.class, args);
    }

}
