package com.samyak.covidtracker.ui.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.samyak.covidtracker.R;
import com.samyak.covidtracker.adapter.CountryAdapter;
import com.samyak.covidtracker.api.ApiUtilities;
import com.samyak.covidtracker.model.CountryData;
import com.samyak.covidtracker.utils.WhoCsvParser;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CountryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private LinearProgressIndicator progressBar;
    private TextView emptyState;
    private EditText searchBar;
    private ImageButton btnClear;
    private List<CountryData> list;
    private CountryAdapter adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_country);

        recyclerView = findViewById(R.id.countries);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyState = findViewById(R.id.emptyState);
        searchBar = findViewById(R.id.searchBar);
        btnClear = findViewById(R.id.btnClear);
        list = new ArrayList<>();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnClear.setOnClickListener(v -> searchBar.setText(""));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new CountryAdapter(this, list);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setColorSchemeColors(ContextCompat.getColor(this, R.color.blue_pie));
        swipeRefresh.setProgressBackgroundColorSchemeColor(ContextCompat.getColor(this, R.color.card_bg));
        swipeRefresh.setOnRefreshListener(() -> loadCountries(true));

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString();
                btnClear.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                filter(query);
            }
        });

        loadCountries(false);
    }

    private void loadCountries(boolean fromSwipe) {
        if (!fromSwipe) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiUtilities.getApiInterface().getGlobalTableCsv().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call,
                                   @NonNull Response<ResponseBody> response) {
                ResponseBody body = response.body();
                if (!response.isSuccessful() || body == null) {
                    hideLoading();
                    showError("Couldn't load countries");
                    return;
                }
                String lastModified = response.headers().get("Last-Modified");
                executor.execute(() -> {
                    try {
                        String csv = body.string();
                        List<CountryData> parsed = WhoCsvParser.parse(csv, lastModified);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            hideLoading();
                            list.clear();
                            list.addAll(parsed);
                            filter(searchBar.getText().toString());
                        });
                    } catch (IOException e) {
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                hideLoading();
                                showError("Couldn't read WHO data");
                            }
                        });
                    }
                });
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                hideLoading();
                showError("Network error. Check your connection.");
            }
        });
    }

    private void filter(String text) {
        String query = text.trim().toLowerCase(Locale.US);
        List<CountryData> filterList = new ArrayList<>();
        for (CountryData item : list) {
            if (item.getCountry().toLowerCase(Locale.US).contains(query)
                    || item.getRegion().toLowerCase(Locale.US).contains(query)) {
                filterList.add(item);
            }
        }
        adapter.filterList(filterList);

        if (filterList.isEmpty() && !list.isEmpty()) {
            emptyState.setText("No countries matching \"" + text.trim() + "\"");
            emptyState.setVisibility(View.VISIBLE);
        } else {
            emptyState.setVisibility(View.GONE);
        }
    }

    private void hideLoading() {
        progressBar.setVisibility(View.INVISIBLE);
        swipeRefresh.setRefreshing(false);
    }

    private void showError(String message) {
        Snackbar.make(recyclerView, message, Snackbar.LENGTH_LONG)
                .setAction("Retry", v -> loadCountries(false))
                .show();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.stay, R.anim.slide_out_bottom);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
