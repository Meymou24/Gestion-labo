package com.example.Gestion.Laboratoire.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSchemaFixRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSchemaFixRunner.class);
    private final JdbcTemplate jdbcTemplate;

    public DatabaseSchemaFixRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            if (!hasIncorrectUniqueOnAnalysesId()) {
                return;
            }

            log.info("Correction de la table demande_analyse_analyses en cours...");

            jdbcTemplate.execute(
                "CREATE TABLE demande_analyse_analyses_fix (" +
                "demande_analyse_id BIGINT NOT NULL, " +
                "analyses_id BIGINT NOT NULL, " +
                "PRIMARY KEY (demande_analyse_id, analyses_id)" +
                ")"
            );

            jdbcTemplate.execute(
                "INSERT INTO demande_analyse_analyses_fix (demande_analyse_id, analyses_id) " +
                "SELECT demande_analyse_id, analyses_id FROM demande_analyse_analyses"
            );

            jdbcTemplate.execute("DROP TABLE demande_analyse_analyses");
            jdbcTemplate.execute("RENAME TABLE demande_analyse_analyses_fix TO demande_analyse_analyses");

            addForeignKeySafely(
                "fk_daa_demande",
                "demande_analyse_id",
                "demande_analyse",
                "id"
            );
            addForeignKeySafely(
                "fk_daa_analyse",
                "analyses_id",
                "analyse",
                "id"
            );

            log.info("Table demande_analyse_analyses corrigée avec succès.");
        } catch (Exception e) {
            log.warn("Correction schéma demande_analyse_analyses: {}", e.getMessage());
        }

        migrerNomAnalyse();
        migrerDateAnalyse();
    }

    private void migrerNomAnalyse() {
        try {
            List<String> columns = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME FROM information_schema.COLUMNS " +
                "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'analyse'",
                String.class
            );

            boolean hasOld = columns.stream().anyMatch(c -> c.equalsIgnoreCase("NomAnalyse"));
            boolean hasNew = columns.stream().anyMatch(c -> c.equalsIgnoreCase("nom_analyse"));

            if (hasOld && hasNew) {
                int updated = jdbcTemplate.update(
                    "UPDATE analyse SET nom_analyse = NomAnalyse " +
                    "WHERE (nom_analyse IS NULL OR nom_analyse = '') AND NomAnalyse IS NOT NULL AND NomAnalyse != ''"
                );
                if (updated > 0) {
                    log.info("Migration nom_analyse: {} ligne(s) mise(s) à jour.", updated);
                }
            }
        } catch (Exception e) {
            log.debug("Migration nom_analyse: {}", e.getMessage());
        }
    }

    private void migrerDateAnalyse() {
        try {
            int updated = jdbcTemplate.update(
                "UPDATE demande_analyse SET date_analyse = date_demande " +
                "WHERE (date_analyse IS NULL) AND statut LIKE '%TERMINE%' AND date_demande IS NOT NULL"
            );
            if (updated > 0) {
                log.info("Migration date_analyse: {} ligne(s) mise(s) à jour.", updated);
            }
        } catch (Exception e) {
            log.debug("Migration date_analyse: {}", e.getMessage());
        }
    }

    private boolean hasIncorrectUniqueOnAnalysesId() {
        List<String> badIndexes = jdbcTemplate.queryForList(
            "SELECT INDEX_NAME FROM information_schema.STATISTICS " +
            "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'demande_analyse_analyses' " +
            "AND COLUMN_NAME = 'analyses_id' AND NON_UNIQUE = 0 " +
            "GROUP BY INDEX_NAME HAVING COUNT(*) = 1",
            String.class
        );
        return !badIndexes.isEmpty();
    }

    private void addForeignKeySafely(String name, String column, String refTable, String refColumn) {
        try {
            jdbcTemplate.execute(
                "ALTER TABLE demande_analyse_analyses ADD CONSTRAINT " + name +
                " FOREIGN KEY (" + column + ") REFERENCES " + refTable + "(" + refColumn + ")"
            );
        } catch (Exception e) {
            log.debug("FK {} non ajoutée: {}", name, e.getMessage());
        }
    }
}
