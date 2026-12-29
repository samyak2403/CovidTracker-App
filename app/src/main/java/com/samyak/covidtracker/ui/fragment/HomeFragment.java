package com.samyak.covidtracker.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.samyak.covidtracker.R;
import com.samyak.covidtracker.api.ApiUtilities;
import com.samyak.covidtracker.model.CountryData;
import com.samyak.covidtracker.ui.activity.CountryActivity;
import com.samyak.covidtracker.utils.FormatUtils;
import com.samyak.covidtracker.utils.MotionUtils;
import com.samyak.covidtracker.utils.WhoCsvParser;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import org.eazegraph.lib.charts.PieChart;
import org.eazegraph.lib.models.PieModel;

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

public class HomeFragment extends Fragment {

    private static final String ARG_COUNTRY = "country";
    private static final String DEFAULT_COUNTRY = "Global";

    private SwipeRefreshLayout swipeRefresh;
    private LinearProgressIndicator progressBar;
    private View countryChip;
    private TextView countryNameTV, dateTV, pctCases, pctDeath, heroNew7d;
    private TextView totalCases, cases7dBadge, newCases7d, newCases24h;
    private TextView totalDeaths, deaths7dBadge, casesPer100k, deathsPer100k;
    private TextView regionName, deaths24h;
    private PieChart pieChart;
    private View[] statCards;

    private final List<CountryData> list = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private String country = DEFAULT_COUNTRY;
    private boolean hasAnimatedEntrance = false;

    public static HomeFragment newInstance(@Nullable String country) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_COUNTRY, country != null ? country : DEFAULT_COUNTRY);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String argCountry = getArguments().getString(ARG_COUNTRY);
            if (argCountry != null) {
                country = argCountry;
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);

        swipeRefresh.setColorSchemeColors(ContextCompat.getColor(requireContext(), R.color.blue_pie));
        swipeRefresh.setProgressBackgroundColorSchemeColor(ContextCompat.getColor(requireContext(), R.color.card_bg));
        swipeRefresh.setOnRefreshListener(() -> loadCountryData(true));

        countryNameTV.setText(country);
        MotionUtils.attachPressFeedback(countryChip);
        countryChip.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), CountryActivity.class));
            if (getActivity() != null) {
                getActivity().overridePendingTransition(R.anim.slide_in_bottom, R.anim.stay);
            }
        });

        for (View card : statCards) {
            MotionUtils.attachPressFeedback(card);
        }

        if (!hasAnimatedEntrance) {
            hasAnimatedEntrance = true;
            for (int i = 0; i < statCards.length; i++) {
                MotionUtils.animateEnter(statCards[i], i * 45L);
            }
        }

        loadCountryData(false);
    }

    public void updateCountry(@Nullable String newCountry) {
        country = newCountry != null ? newCountry : DEFAULT_COUNTRY;
        if (getArguments() != null) {
            getArguments().putString(ARG_COUNTRY, country);
        }
        if (countryNameTV != null) {
            countryNameTV.setText(country);
        }
        if (!list.isEmpty()) {
            bindCountry(country);
        } else if (isAdded()) {
            loadCountryData(false);
        }
    }

    private void loadCountryData(boolean fromSwipe) {
        if (!fromSwipe) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiUtilities.getApiInterface().getGlobalTableCsv().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call,
                                   @NonNull Response<ResponseBody> response) {
                ResponseBody body = response.body();
                if (!response.isSuccessful() || body == null) {
                    if (isAdded()) {
                        hideLoading();
                        showError("Couldn't load WHO report");
                    }
                    return;
                }
                String lastModified = response.headers().get("Last-Modified");
                executor.execute(() -> {
                    try {
                        String csv = body.string();
                        List<CountryData> parsed = WhoCsvParser.parse(csv, lastModified);
                        if (getActivity() == null) {
                            return;
                        }
                        getActivity().runOnUiThread(() -> {
                            if (!isAdded()) {
                                return;
                            }
                            hideLoading();
                            list.clear();
                            list.addAll(parsed);
                            bindCountry(country);
                        });
                    } catch (IOException e) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                if (isAdded()) {
                                    hideLoading();
                                    showError("Couldn't read WHO data");
                                }
                            });
                        }
                    }
                });
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }
                hideLoading();
                showError("Network error. Check your connection.");
            }
        });
    }

    private void bindCountry(String targetCountry) {
        CountryData matched = null;
        for (CountryData data : list) {
            if (data.getCountry().equalsIgnoreCase(targetCountry)) {
                matched = data;
                break;
            }
        }
        if (matched == null && !list.isEmpty()) {
            matched = list.get(0);
            country = matched.getCountry();
            countryNameTV.setText(country);
        }
        if (matched == null) {
            return;
        }

        long cases = matched.getCases();
        long deaths = matched.getDeaths();
        long new7d = matched.getCasesLast7Days();
        long new24h = matched.getCasesLast24Hours();
        long d7d = matched.getDeathsLast7Days();
        long d24h = matched.getDeathsLast24Hours();

        MotionUtils.animateCountUp(totalCases, cases, "", "");
        MotionUtils.animateCountUp(newCases7d, new7d, "", "");
        MotionUtils.animateCountUp(totalDeaths, deaths, "", "");
        MotionUtils.animateCountUp(casesPer100k, matched.getCasesPer100k(), "", "");

        cases7dBadge.setText("+" + FormatUtils.formatNumber(new7d) + " (7d)");
        newCases24h.setText("24h: +" + FormatUtils.formatNumber(new24h));
        deaths7dBadge.setText("+" + FormatUtils.formatNumber(d7d) + " (7d)");
        deathsPer100k.setText("Deaths / 100k: " + FormatUtils.formatNumber(matched.getDeathsPer100k()));
        regionName.setText(matched.getRegion());
        deaths24h.setText("24h deaths: +" + FormatUtils.formatNumber(d24h));

        dateTV.setText(matched.getUpdatedAt());
        heroNew7d.setText("+" + FormatUtils.formatNumber(new7d));

        double cfr = cases > 0 ? (deaths * 100.0) / cases : 0.0;
        pctCases.setText(cases > 0 ? String.format(Locale.US, "%.1f%%", 100.0 - cfr) : "--");
        pctDeath.setText(cases > 0 ? String.format(Locale.US, "%.1f%%", cfr) : "--");

        long nonFatal = Math.max(0L, cases - deaths);
        pieChart.clearChart();
        pieChart.addPieSlice(new PieModel("Total Cases", nonFatal, ContextCompat.getColor(requireContext(), R.color.blue_pie)));
        pieChart.addPieSlice(new PieModel("Deaths", deaths, ContextCompat.getColor(requireContext(), R.color.red_pie)));
        if (cases > 0) {
            if (MotionUtils.isReducedMotion(requireContext())) {
                pieChart.update();
            } else {
                pieChart.startAnimation();
            }
        }
    }

    private void hideLoading() {
        progressBar.setVisibility(View.INVISIBLE);
        swipeRefresh.setRefreshing(false);
    }

    private void showError(String message) {
        View root = getView();
        if (root != null) {
            Snackbar.make(root, message, Snackbar.LENGTH_LONG)
                    .setAction("Retry", v -> loadCountryData(false))
                    .show();
        }
    }

    private void initViews(View view) {
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        progressBar = view.findViewById(R.id.progressBar);
        countryChip = view.findViewById(R.id.countryChip);
        countryNameTV = view.findViewById(R.id.cname);
        dateTV = view.findViewById(R.id.date);
        pctCases = view.findViewById(R.id.pctCases);
        pctDeath = view.findViewById(R.id.pctDeath);
        heroNew7d = view.findViewById(R.id.heroNew7d);
        totalCases = view.findViewById(R.id.totalCases);
        cases7dBadge = view.findViewById(R.id.cases7dBadge);
        newCases7d = view.findViewById(R.id.newCases7d);
        newCases24h = view.findViewById(R.id.newCases24h);
        totalDeaths = view.findViewById(R.id.totalDeaths);
        deaths7dBadge = view.findViewById(R.id.deaths7dBadge);
        casesPer100k = view.findViewById(R.id.casesPer100k);
        deathsPer100k = view.findViewById(R.id.deathsPer100k);
        regionName = view.findViewById(R.id.regionName);
        deaths24h = view.findViewById(R.id.deaths24h);
        pieChart = view.findViewById(R.id.pieChart);
        statCards = new View[]{
                view.findViewById(R.id.cardCases),
                view.findViewById(R.id.cardNew7d),
                view.findViewById(R.id.cardDeaths),
                view.findViewById(R.id.cardPer100k),
                view.findViewById(R.id.cardRegion)
        };
    }

    @Override
    public void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
