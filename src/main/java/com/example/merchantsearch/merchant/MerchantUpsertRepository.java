package com.example.merchantsearch.merchant;


import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MerchantUpsertRepository {
    private static final String UPSERT_SQL = """
            insert into merchant_location(bin, name, city, address, latitude, longitude, updated_at)
            values
            (?, ?, ?, ?, ?, ?, now())
            ON CONFLICT (bin)
            DO UPDATE SET
            name = excluded.name,
            city = excluded.city,
            address = excluded.address,
            latitude = excluded.latitude,
            longitude = excluded.longitude,
            updated_at = now()
            """;

    private static final String OUTBOX_SQL = """
            INSERT INTO merchant_outbox (bin) VALUES (?)
            """;

    private final JdbcTemplate jdbcTemplate;
    private final static int BATCH_SIZE = 50;

    @Transactional
    public int upsert(List<MerchantImportRow> rows){
        if(rows.isEmpty()){
            return 0;
        }

        jdbcTemplate.batchUpdate(UPSERT_SQL, rows, BATCH_SIZE, (ps, row)->{
            ps.setString(1, row.bin());
            ps.setString(2, row.name());
            ps.setString(3, row.city());
            ps.setString(4, row.address());
            ps.setDouble(5, row.latitude());
            ps.setDouble(6, row.longitude());
        });

        jdbcTemplate.batchUpdate(OUTBOX_SQL, rows, BATCH_SIZE, (ps, row)->{
            ps.setString(1, row.bin());
        });

        return rows.size();
    }


}
