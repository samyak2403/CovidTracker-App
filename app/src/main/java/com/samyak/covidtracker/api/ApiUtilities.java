package com.samyak.covidtracker.api;

import retrofit2.Retrofit;

public class ApiUtilities {

    private static Retrofit retrofit = null;

    public static ApiInterface getApiInterface() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(ApiInterface.BASE_URL)
                    .build();
        }
        return retrofit.create(ApiInterface.class);
    }

}
