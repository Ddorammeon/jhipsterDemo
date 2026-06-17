package com.mycompany.myapp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Ensures AUTO_INCREMENT continues from MAX(id)+1 instead of JHipster's startWith=1500 or hardcoded values.
 */
@Component
public class AutoIncrementConfigurer {

    private static final Logger LOG = LoggerFactory.getLogger(AutoIncrementConfigurer.class);

    private static final String[] TABLES = { "asset", "transfer_record", "repair_ticket", "asset_service_record", "inventory_check" };

    private final JdbcTemplate jdbcTemplate;

    public AutoIncrementConfigurer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void resetAutoIncrements() {
        for (String table : TABLES) {
            try {
                Long maxId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) FROM " + table, Long.class);
                if (maxId == null) {
                    maxId = 0L;
                }
                long nextId = maxId + 1;
                jdbcTemplate.execute("ALTER TABLE " + table + " AUTO_INCREMENT = " + nextId);
                LOG.debug("Set {} AUTO_INCREMENT to {}", table, nextId);
            } catch (Exception e) {
                LOG.warn("Could not reset AUTO_INCREMENT for {}: {}", table, e.getMessage());
            }
        }
    }
}
