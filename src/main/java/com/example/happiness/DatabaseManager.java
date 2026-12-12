package com.example.happiness;

import java.sql.*;
import java.util.*;

public class DatabaseManager {
    private final String dbUrl;

    public DatabaseManager(String dbFilePath) {
        this.dbUrl = "jdbc:sqlite:" + dbFilePath;
    }

    public void initSchema() throws SQLException {
        String createRegions = "CREATE TABLE IF NOT EXISTS regions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE)";

        String createHappiness = "CREATE TABLE IF NOT EXISTS country_happiness (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "country_name TEXT NOT NULL UNIQUE, " +
                "region_id INTEGER NOT NULL, " +
                "happiness_rank INTEGER NOT NULL, " +
                "happiness_score REAL NOT NULL, " +
                "standard_error REAL NOT NULL, " +
                "economy_gdp REAL NOT NULL, " +
                "family REAL NOT NULL, " +
                "health_life_expectancy REAL NOT NULL, " +
                "freedom REAL NOT NULL, " +
                "trust_corruption REAL NOT NULL, " +
                "generosity REAL NOT NULL, " +
                "dystopia_residual REAL NOT NULL, " +
                "FOREIGN KEY (region_id) REFERENCES regions(id))";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createRegions);
            stmt.execute(createHappiness);
        }
    }

    public void saveRecords(List<CountryHappinessRecord> records) throws SQLException {
        String insertRegion = "INSERT OR IGNORE INTO regions (name) VALUES (?)";
        String selectRegionId = "SELECT id FROM regions WHERE name = ?";
        String insertRecord = "INSERT OR REPLACE INTO country_happiness (" +
                "country_name, region_id, happiness_rank, happiness_score, standard_error, " +
                "economy_gdp, family, health_life_expectancy, freedom, trust_corruption, " +
                "generosity, dystopia_residual" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(dbUrl)) {
            conn.setAutoCommit(false);
            try (PreparedStatement psRegion = conn.prepareStatement(insertRegion);
                 PreparedStatement psGetRegion = conn.prepareStatement(selectRegionId);
                 PreparedStatement psRecord = conn.prepareStatement(insertRecord)) {

                Map<String, Integer> regionCache = new HashMap<>();

                for (CountryHappinessRecord r : records) {
                    psRegion.setString(1, r.getRegion());
                    psRegion.executeUpdate();

                    Integer regionId = regionCache.get(r.getRegion());
                    if (regionId == null) {
                        psGetRegion.setString(1, r.getRegion());
                        try (ResultSet rs = psGetRegion.executeQuery()) {
                            if (rs.next()) {
                                regionId = rs.getInt("id");
                                regionCache.put(r.getRegion(), regionId);
                            }
                        }
                    }

                    psRecord.setString(1, r.getCountry());
                    psRecord.setInt(2, regionId);
                    psRecord.setInt(3, r.getHappinessRank());
                    psRecord.setDouble(4, r.getHappinessScore());
                    psRecord.setDouble(5, r.getStandardError());
                    psRecord.setDouble(6, r.getEconomyGdp());
                    psRecord.setDouble(7, r.getFamily());
                    psRecord.setDouble(8, r.getHealthLifeExpectancy());
                    psRecord.setDouble(9, r.getFreedom());
                    psRecord.setDouble(10, r.getTrustCorruption());
                    psRecord.setDouble(11, r.getGenerosity());
                    psRecord.setDouble(12, r.getDystopiaResidual());
                    psRecord.addBatch();
                }

                psRecord.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Map<String, Double> getAverageHappinessByRegion() throws SQLException {
        String sql = "SELECT r.name AS region, " +
                "COUNT(*) AS countries_count, " +
                "ROUND(AVG(ch.happiness_score), 3) AS avg_score, " +
                "ROUND(AVG(ch.economy_gdp), 3) AS avg_gdp " +
                "FROM country_happiness ch " +
                "JOIN regions r ON ch.region_id = r.id " +
                "GROUP BY r.id, r.name " +
                "ORDER BY avg_score DESC";

        Map<String, Double> result = new LinkedHashMap<>();
        System.out.println("\n=== 1. Средний индекс счастья и ВВП по регионам ===");
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String region = rs.getString("region");
                int count = rs.getInt("countries_count");
                double avgScore = rs.getDouble("avg_score");
                double avgGdp = rs.getDouble("avg_gdp");
                result.put(region, avgScore);
                System.out.printf("%-35s | стран: %2d | ср. счастье: %.3f | ср. экономика: %.3f%n",
                        region, count, avgScore, avgGdp);
            }
        }
        return result;
    }

    public Map<String, Double> getTop10CountriesByHappiness() throws SQLException {
        String sql = "SELECT ch.happiness_rank, ch.country_name, r.name AS region, ch.happiness_score " +
                "FROM country_happiness ch " +
                "JOIN regions r ON ch.region_id = r.id " +
                "ORDER BY ch.happiness_score DESC " +
                "LIMIT 10";

        Map<String, Double> result = new LinkedHashMap<>();
        System.out.println("\n=== 2. Топ-10 стран по показателю счастья ===");
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int rank = rs.getInt("happiness_rank");
                String country = rs.getString("country_name");
                String region = rs.getString("region");
                double score = rs.getDouble("happiness_score");
                result.put(country, score);
                System.out.printf("#%-3d %-18s | %-32s | %.3f%n", rank, country, region, score);
            }
        }
        return result;
    }

    public void printCountriesWithHighFreedom(double minFreedom) throws SQLException {
        String sql = "SELECT ch.country_name, r.name AS region, ch.freedom, ch.happiness_score " +
                "FROM country_happiness ch " +
                "JOIN regions r ON ch.region_id = r.id " +
                "WHERE ch.freedom > ? " +
                "ORDER BY ch.freedom DESC";

        System.out.println("\n=== 3. Страны с показателем свободы (Freedom) > " + minFreedom + " ===");
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, minFreedom);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.printf("%-22s | %-34s | freedom: %.5f | score: %.3f%n",
                            rs.getString("country_name"),
                            rs.getString("region"),
                            rs.getDouble("freedom"),
                            rs.getDouble("happiness_score"));
                }
            }
        }
    }
}
