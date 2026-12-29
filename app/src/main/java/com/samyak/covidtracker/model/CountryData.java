package com.samyak.covidtracker.model;

public class CountryData {
    private final String country;
    private final String region;
    private final long cases;
    private final long casesPer100k;
    private final long casesLast7Days;
    private final long casesLast24Hours;
    private final long deaths;
    private final long deathsPer100k;
    private final long deathsLast7Days;
    private final long deathsLast24Hours;
    private final String updatedAt;

    public CountryData(String country,
                       String region,
                       long cases,
                       long casesPer100k,
                       long casesLast7Days,
                       long casesLast24Hours,
                       long deaths,
                       long deathsPer100k,
                       long deathsLast7Days,
                       long deathsLast24Hours,
                       String updatedAt) {
        this.country = country;
        this.region = region;
        this.cases = cases;
        this.casesPer100k = casesPer100k;
        this.casesLast7Days = casesLast7Days;
        this.casesLast24Hours = casesLast24Hours;
        this.deaths = deaths;
        this.deathsPer100k = deathsPer100k;
        this.deathsLast7Days = deathsLast7Days;
        this.deathsLast24Hours = deathsLast24Hours;
        this.updatedAt = updatedAt;
    }

    public String getCountry() {
        return country;
    }

    public String getRegion() {
        return region;
    }

    public long getCases() {
        return cases;
    }

    public long getCasesPer100k() {
        return casesPer100k;
    }

    public long getCasesLast7Days() {
        return casesLast7Days;
    }

    public long getCasesLast24Hours() {
        return casesLast24Hours;
    }

    public long getDeaths() {
        return deaths;
    }

    public long getDeathsPer100k() {
        return deathsPer100k;
    }

    public long getDeathsLast7Days() {
        return deathsLast7Days;
    }

    public long getDeathsLast24Hours() {
        return deathsLast24Hours;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
