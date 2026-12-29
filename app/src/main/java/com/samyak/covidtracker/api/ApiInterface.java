package com.samyak.covidtracker.api;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiInterface {

    // Official WHO open-data endpoint (~12 KB compact table, updated weekly)
    String BASE_URL = "https://srhdpeuwpubsa.blob.core.windows.net/whdh/COVID/";

    @GET("WHO-COVID-19-global-table-data.csv")
    Call<ResponseBody> getGlobalTableCsv();

}
