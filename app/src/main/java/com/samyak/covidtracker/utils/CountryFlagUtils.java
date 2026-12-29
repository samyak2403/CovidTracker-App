package com.samyak.covidtracker.utils;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Resolves WHO country/territory names to ISO-2 codes and flagcdn.com PNG URLs
 * without bundling 250+ flag drawables into the APK.
 */
public final class CountryFlagUtils {

    private static final String FLAG_BASE_URL = "https://flagcdn.com/w80/";
    private static final Map<String, String> NAME_TO_ISO = new HashMap<>();

    static {
        for (String iso : Locale.getISOCountries()) {
            String englishName = new Locale("", iso).getDisplayCountry(Locale.ENGLISH);
            NAME_TO_ISO.put(normalize(englishName), iso.toLowerCase(Locale.US));
        }

        // WHO official naming overrides
        put("bolivia (plurinational state of)", "bo");
        put("bonaire, saint eustatius and saba", "bq");
        put("british virgin islands", "vg");
        put("brunei darussalam", "bn");
        put("cabo verde", "cv");
        put("congo", "cg");
        put("cote d'ivoire", "ci");
        put("curacao", "cw");
        put("czechia", "cz");
        put("democratic people's republic of korea", "kp");
        put("democratic republic of the congo", "cd");
        put("eswatini", "sz");
        put("falkland islands (malvinas)", "fk");
        put("french guiana", "gf");
        put("holy see", "va");
        put("iran (islamic republic of)", "ir");
        put("kosovo (in accordance with un security council resolution 1244 (1999))", "xk");
        put("lao people's democratic republic", "la");
        put("micronesia (federated states of)", "fm");
        put("myanmar", "mm");
        put("netherlands (kingdom of the)", "nl");
        put("north macedonia", "mk");
        put("occupied palestinian territory, including east jerusalem", "ps");
        put("pitcairn", "pn");
        put("republic of korea", "kr");
        put("republic of moldova", "md");
        put("reunion", "re");
        put("russian federation", "ru");
        put("saint barthelemy", "bl");
        put("saint helena", "sh");
        put("saint martin (french part)", "mf");
        put("sao tome and principe", "st");
        put("sint maarten (dutch part)", "sx");
        put("syrian arab republic", "sy");
        put("timor-leste", "tl");
        put("turkiye", "tr");
        put("turkey", "tr");
        put("united kingdom of great britain and northern ireland", "gb");
        put("united republic of tanzania", "tz");
        put("united states of america", "us");
        put("united states virgin islands", "vi");
        put("venezuela (bolivarian republic of)", "ve");
        put("viet nam", "vn");
        put("wallis and futuna", "wf");
    }

    private CountryFlagUtils() {
    }

    public static String getIsoCode(String countryName) {
        if (countryName == null) {
            return null;
        }
        String key = normalize(countryName);
        if (key.isEmpty() || "global".equals(key) || key.startsWith("international ")) {
            return null;
        }
        return NAME_TO_ISO.get(key);
    }

    public static String getFlagUrl(String countryName) {
        String iso = getIsoCode(countryName);
        return iso != null ? FLAG_BASE_URL + iso + ".png" : null;
    }

    private static void put(String name, String iso) {
        NAME_TO_ISO.put(normalize(name), iso);
    }

    private static String normalize(String input) {
        String stripped = Normalizer.normalize(input.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return stripped.toLowerCase(Locale.US);
    }
}
