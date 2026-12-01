package com.example.merchantsearch.merchant;

import java.util.List;

public record ImportReport(int total, int valid, List<RowError> errors) {
}
