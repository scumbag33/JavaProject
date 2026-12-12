package com.example.happiness;

public class CountryHappinessRecord {
    private final String country;
    private final String region;
    private final int happinessRank;
    private final double happinessScore;
    private final double standardError;
    private final double economyGdp;
    private final double family;
    private final double healthLifeExpectancy;
    private final double freedom;
    private final double trustCorruption;
    private final double generosity;
    private final double dystopiaResidual;

    public CountryHappinessRecord(
            String country,
            String region,
            int happinessRank,
            double happinessScore,
            double standardError,
            double economyGdp,
            double family,
            double healthLifeExpectancy,
            double freedom,
            double trustCorruption,
            double generosity,
            double dystopiaResidual
    ) {
        this.country = country;
        this.region = region;
        this.happinessRank = happinessRank;
        this.happinessScore = happinessScore;
        this.standardError = standardError;
        this.economyGdp = economyGdp;
        this.family = family;
        this.healthLifeExpectancy = healthLifeExpectancy;
        this.freedom = freedom;
        this.trustCorruption = trustCorruption;
        this.generosity = generosity;
        this.dystopiaResidual = dystopiaResidual;
    }

    public String getCountry() { return country; }
    public String getRegion() { return region; }
    public int getHappinessRank() { return happinessRank; }
    public double getHappinessScore() { return happinessScore; }
    public double getStandardError() { return standardError; }
    public double getEconomyGdp() { return economyGdp; }
    public double getFamily() { return family; }
    public double getHealthLifeExpectancy() { return healthLifeExpectancy; }
    public double getFreedom() { return freedom; }
    public double getTrustCorruption() { return trustCorruption; }
    public double getGenerosity() { return generosity; }
    public double getDystopiaResidual() { return dystopiaResidual; }
}
