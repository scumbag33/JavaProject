package com.example.happiness;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        String csvPath = "data/happiness_2015.csv";
        String dbPath = "happiness.db";

        try {
            CsvReaderService csvReader = new CsvReaderService();
            List<CountryHappinessRecord> records = csvReader.readFromCsv(csvPath);
            System.out.println("Загружено записей из CSV: " + records.size());

            DatabaseManager dbManager = new DatabaseManager(dbPath);
            dbManager.initSchema();
            dbManager.saveRecords(records);
            System.out.println("Данные сохранены в БД SQLite: " + dbPath);

            Map<String, Double> regionAvg = dbManager.getAverageHappinessByRegion();
            Map<String, Double> top10 = dbManager.getTop10CountriesByHappiness();
            dbManager.printCountriesWithHighFreedom(0.60);

            ChartService chartService = new ChartService();
            chartService.saveBarChart(
                    "Average Happiness Score by Region (2015)",
                    "Region",
                    "Happiness Score",
                    regionAvg,
                    "screenshots/java_regions_chart.png"
            );
            chartService.saveBarChart(
                    "Top 10 Countries by Happiness Score (2015)",
                    "Country",
                    "Happiness Score",
                    top10,
                    "screenshots/java_top10_chart.png"
            );
            System.out.println("\nДиаграммы сохранены в папку screenshots/");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
