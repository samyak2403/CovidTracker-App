package com.samyak.covidtracker.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.samyak.covidtracker.R;
import com.samyak.covidtracker.model.CountryData;
import com.samyak.covidtracker.ui.activity.CountryActivity;
import com.samyak.covidtracker.ui.activity.MainActivity;
import com.samyak.covidtracker.utils.CountryFlagUtils;
import com.samyak.covidtracker.utils.FormatUtils;
import com.samyak.covidtracker.utils.MotionUtils;
import com.bumptech.glide.Glide;

import java.util.List;

public class CountryAdapter extends RecyclerView.Adapter<CountryAdapter.CountryViewHolder> {

    private final Context context;
    private List<CountryData> list;

    public CountryAdapter(Context context, List<CountryData> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public CountryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.country_item_layout, parent, false);
        MotionUtils.attachPressFeedback(view);
        return new CountryViewHolder(view);
    }

    public void filterList(List<CountryData> filterList) {
        list = filterList;
        notifyDataSetChanged();
    }

    @Override
    public void onBindViewHolder(@NonNull CountryViewHolder holder, int position) {
        CountryData data = list.get(position);

        holder.sno.setText(String.valueOf(position + 1));
        holder.countryName.setText(data.getCountry());
        holder.countryRegion.setText(data.getRegion());
        holder.countryCases.setText(FormatUtils.formatNumber(data.getCases()));

        String flagUrl = CountryFlagUtils.getFlagUrl(data.getCountry());
        if (flagUrl != null) {
            holder.countryFlag.setVisibility(View.VISIBLE);
            holder.globeIcon.setVisibility(View.GONE);
            Glide.with(context)
                    .load(flagUrl)
                    .placeholder(R.drawable.flag_placeholder)
                    .error(R.drawable.flag_placeholder)
                    .centerCrop()
                    .into(holder.countryFlag);
        } else {
            Glide.with(context).clear(holder.countryFlag);
            holder.countryFlag.setVisibility(View.GONE);
            holder.globeIcon.setVisibility(View.VISIBLE);
        }

        if (data.getCasesLast7Days() > 0L) {
            holder.countryDelta.setText("+" + FormatUtils.formatNumber(data.getCasesLast7Days()) + " (7d)");
            holder.countryDelta.setVisibility(View.VISIBLE);
        } else {
            holder.countryDelta.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MainActivity.class);
            intent.putExtra(MainActivity.EXTRA_COUNTRY, data.getCountry());
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            context.startActivity(intent);
            if (context instanceof CountryActivity) {
                ((CountryActivity) context).finish();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class CountryViewHolder extends RecyclerView.ViewHolder {

        private final TextView sno, countryName, countryRegion, countryCases, countryDelta;
        private final ImageView countryFlag, globeIcon;

        public CountryViewHolder(@NonNull View itemView) {
            super(itemView);
            sno = itemView.findViewById(R.id.sno);
            countryFlag = itemView.findViewById(R.id.countryFlag);
            globeIcon = itemView.findViewById(R.id.globeIcon);
            countryName = itemView.findViewById(R.id.counteryName);
            countryRegion = itemView.findViewById(R.id.countryRegion);
            countryCases = itemView.findViewById(R.id.counteryCases);
            countryDelta = itemView.findViewById(R.id.countryDelta);
        }
    }
}
