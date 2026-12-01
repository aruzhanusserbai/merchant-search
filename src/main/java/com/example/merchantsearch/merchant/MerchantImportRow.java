package com.example.merchantsearch.merchant;

import jakarta.validation.constraints.*;

public record MerchantImportRow(long line,
                                @NotBlank @Pattern(regexp = "\\d{12}")
                                String bin,

                                @NotBlank @Size(max = 255)
                                String name,

                                @NotBlank @Size(max = 255)
                                String city,

                                @NotBlank @Size(max = 255)
                                String address,

                                @NotNull @DecimalMin("-90")  @DecimalMax("90")
                                Double latitude,

                                @NotNull @DecimalMin("-180") @DecimalMax("180")
                                Double longitude
                                ) {
}
