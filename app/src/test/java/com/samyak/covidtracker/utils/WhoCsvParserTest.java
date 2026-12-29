package com.samyak.covidtracker.utils;

import com.samyak.covidtracker.model.CountryData;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WhoCsvParserTest {

    @Test
    public void parsesScientificNotationQuotedNamesAndSortsGlobalFirst() {
        String sampleCsv =
                "Name,WHO Region,Cases - cumulative total,Cases - cumulative total per 100000 population,"
                        + "Cases - newly reported in last 7 days,Cases - newly reported in last 7 days per 100000 population,"
                        + "Cases - newly reported in last 24 hours,Deaths - cumulative total,"
                        + "Deaths - cumulative total per 100000 population,Deaths - newly reported in last 7 days,"
                        + "Deaths - newly reported in last 7 days per 100000 population,Deaths - newly reported in last 24 hours\n"
                        + "India,South-East Asia,45056221,3160,,,,533849,37,,,\n"
                        + "\"Korea, Republic of\",Western Pacific,34571873,67425,0,,0,35934,70,0,,0\n"
                        + "Global,,7.79884552E8,9800,48822.0,,48822.0,7120494.0,90,274.0,,274.0\n";

        List<CountryData> result = WhoCsvParser.parse(sampleCsv, "Mon, 28 Dec 2026 16:37:40 GMT");

        assertEquals(3, result.size());

        CountryData global = result.get(0);
        assertEquals("Global", global.getCountry());
        assertEquals("Worldwide", global.getRegion());
        assertEquals(779884552L, global.getCases());
        assertEquals(48822L, global.getCasesLast7Days());
        assertEquals(7120494L, global.getDeaths());
        assertEquals(274L, global.getDeathsLast7Days());
        assertTrue(global.getUpdatedAt().contains("Dec 28, 2026"));

        assertEquals("India", result.get(1).getCountry());
        assertEquals(45056221L, result.get(1).getCases());
        assertEquals(0L, result.get(1).getCasesLast7Days());

        assertEquals("Korea, Republic of", result.get(2).getCountry());
        assertEquals(34571873L, result.get(2).getCases());
    }

    @Test
    public void getInitialsHandlesSingleAndMultiWordNames() {
        assertEquals("GL", FormatUtils.getInitials("Global"));
        assertEquals("US", FormatUtils.getInitials("United States of America"));
        assertEquals("IN", FormatUtils.getInitials("India"));
    }

    @Test
    public void resolvesWhoCountryNamesToFlagUrls() {
        assertEquals("https://flagcdn.com/w80/us.png", CountryFlagUtils.getFlagUrl("United States of America"));
        assertEquals("https://flagcdn.com/w80/kr.png", CountryFlagUtils.getFlagUrl("Republic of Korea"));
        assertEquals("https://flagcdn.com/w80/in.png", CountryFlagUtils.getFlagUrl("India"));
        assertEquals("https://flagcdn.com/w80/de.png", CountryFlagUtils.getFlagUrl("Germany"));
        assertEquals("https://flagcdn.com/w80/jp.png", CountryFlagUtils.getFlagUrl("Japan"));
        assertEquals("https://flagcdn.com/w80/cn.png", CountryFlagUtils.getFlagUrl("China"));
        assertEquals("https://flagcdn.com/w80/tr.png", CountryFlagUtils.getFlagUrl("Türkiye"));
        assertEquals(null, CountryFlagUtils.getFlagUrl("Global"));
        assertEquals(null, CountryFlagUtils.getFlagUrl("International conveyance (Diamond Princess)"));
    }
}
