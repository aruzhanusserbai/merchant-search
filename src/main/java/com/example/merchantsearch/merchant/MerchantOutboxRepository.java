package com.example.merchantsearch.merchant;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MerchantOutboxRepository {
    private final JdbcTemplate jdbcTemplate;


    public List<OutboxEntry> lockBatch(int limit){
        return jdbcTemplate.query("""
            SELECT id, bin FROM merchant_outbox
            WHERE processed_at IS NULL
            ORDER BY id
            LIMIT ?
            FOR UPDATE SKIP LOCKED
            """,(rs, n)->new OutboxEntry(rs.getLong("id"), rs.getString("bin")),
                limit);
    }


    public void markProcessed(List<Long> ids) {
        jdbcTemplate.batchUpdate("UPDATE merchant_outbox SET processed_at = now() WHERE id = ?",
                ids, ids.size(),
                (ps, id)->ps.setLong(1,id));
    }
}
