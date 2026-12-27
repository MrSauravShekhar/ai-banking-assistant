package com.saurav.banking;

import java.util.*;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

record Passage(String source, int part, String text) {}

@Service
class PolicyIndex {
    private final JdbcTemplate db;
    private final EmbeddingModel model;

    PolicyIndex(JdbcTemplate db, EmbeddingModel model) {
        this.db = db;
        this.model = model;
    }

    static List<String> chunks(String text) {
        String[] words = text.strip().split("\\s+");
        List<String> result = new ArrayList<>();
        for (int i = 0; i < words.length; i += 100) {
            int end = Math.min(i + 120, words.length);
            result.add(String.join(" ", Arrays.copyOfRange(words, i, end)));
            if (end == words.length) break;
        }
        return result;
    }

    @Transactional
    public int replace(String source, String body) {
        List<String> parts = chunks(body);
        db.queryForObject("select pg_advisory_xact_lock(hashtext(?))", Object.class, source);
        db.update("delete from policy where source=?", source);
        for (int i = 0; i < parts.size(); i++) {
            String text = parts.get(i);
            db.update("insert into policy values (?,?,?,?::vector)", source, i+1, text,
                Arrays.toString(model.embed(text)));
        }
        return parts.size();
    }

    List<Passage> search(String query) {
        return db.query("""
            with ranked as (
              select source, part, body, 1-(embedding <=> ?::vector) as similarity,
                ts_rank(to_tsvector('english',body),plainto_tsquery('english',?)) as lexical
              from policy
            )
            select source,part,body from ranked where similarity >= 0.38 or lexical > 0
            order by 0.7*similarity + 0.3*least(lexical,1) desc,source,part limit 3
            """, (rs,i) -> new Passage(rs.getString(1),rs.getInt(2),rs.getString(3)),
            Arrays.toString(model.embed(query)),query);
    }
}
