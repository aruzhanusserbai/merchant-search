package com.example.merchantsearch.merchant;

import com.example.merchantsearch.search.MerchantDocument;
import com.example.merchantsearch.search.MerchantDocumentMapper;
import com.example.merchantsearch.search.MerchantSearchRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class MerchantImportService {

    private final Validator validator;
    private final MerchantUpsertRepository upsertRepository;

    private Double parseDouble(String value){
        if(value==null || value.isBlank()){
            return null;
        }

        try {
            return Double.parseDouble(value);
        }catch(NumberFormatException e){
            return null;
        }
    }

    public ImportReport importReport(MultipartFile file){
        List<RowError> errors = new ArrayList<>();
        List<MerchantImportRow> validRows = new ArrayList<>();
        int total = 0;

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .get();

        try(Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
            CSVParser parser = format.parse(reader)){
            for(CSVRecord record:parser){
                total++;
                long line = record.getRecordNumber() + 1;

                if (!record.isConsistent()) {
                    errors.add(new RowError(line, null, "Ожидалось 6 колонок, а в строке " + record.size()));
                    continue;
                }

                String bin = record.get("bin");
                String name = record.get("name");
                String city = record.get("city");
                String address = record.get("address");
                String latRaw = record.get("latitude");
                String lonRaw = record.get("longitude");

                Double lat = parseDouble(latRaw);
                Double lon= parseDouble(lonRaw);

                if (lat == null && !latRaw.isBlank()) {
                    errors.add(new RowError(line, bin, "Широта должна быть числом: '" + latRaw + "'"));
                    continue;
                }
                if (lon == null && !lonRaw.isBlank()) {
                    errors.add(new RowError(line, bin, "Долгота должна быть числом: '" + lonRaw + "'"));
                    continue;
                }

                MerchantImportRow row = new MerchantImportRow(line, bin, name, city, address, lat, lon);

                Set<ConstraintViolation<MerchantImportRow>> violations = validator.validate(row);

                if (!violations.isEmpty()) {
                    for (ConstraintViolation<MerchantImportRow> v : violations) {
                        errors.add(new RowError(line, bin, v.getMessage()));
                    }
                    continue;
                }

                validRows.add(row);
            }

            Map<String, List<MerchantImportRow>> byBin = validRows.stream()
                    .collect(Collectors.groupingBy(MerchantImportRow::bin));
            List<MerchantImportRow> rowsToSave = new ArrayList<>();

            for (Map.Entry<String, List<MerchantImportRow>> entry : byBin.entrySet()) {
                String bin = entry.getKey();
                List<MerchantImportRow> rows = entry.getValue();

                if (rows.size() == 1) {
                    rowsToSave.add(rows.get(0));
                    continue;
                }

                String lines = rows.stream()
                        .map(r -> String.valueOf(r.line()))
                        .collect(Collectors.joining(", "));

                String message = "BIN " + bin + " встречается в строках " + lines + ". Оставьте одну строку";

                for (MerchantImportRow r : rows) {
                    errors.add(new RowError(r.line(), bin, message));
                }
            }
            errors.sort(Comparator.comparingLong(RowError::line));

            int saved = upsertRepository.upsert(rowsToSave);
            return new ImportReport(total, saved, errors);
        }catch (IOException e){
            throw new IllegalStateException("Не удалось прочитать файл", e);
        }
    }


}
