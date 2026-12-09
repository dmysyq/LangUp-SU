package com.example.langup.presentation.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.langup.R;
import com.example.langup.domain.model.Series;
import com.example.langup.domain.model.SeriesMetadata;

import java.util.List;
import android.util.Log;

public class SeriesAdapter extends RecyclerView.Adapter<SeriesAdapter.SeriesViewHolder> {
    private List<Series> seriesList;
    private final OnSeriesClickListener listener;

    public interface OnSeriesClickListener {
        void onSeriesClick(Series series);
    }

    public SeriesAdapter(List<Series> seriesList, OnSeriesClickListener listener) {
        this.seriesList = seriesList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SeriesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_series, parent, false);
        return new SeriesViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeriesViewHolder holder, int position) {
        Series series = seriesList.get(position);
        SeriesMetadata metadata = series.getMetadata();
        
        
        holder.titleTextView.setText(metadata.getTitle());

        holder.difficultyTextView.setText(cefr(metadata.getDifficulty()));
        String accent = metadata.getAccent();
        holder.accentTextView.setText(accent);
        holder.accentTextView.setVisibility(accent == null || accent.isEmpty() ? View.GONE : View.VISIBLE);

        holder.countryTextView.setText(metadata.getCountry());
        String source = metadata.getSource();
        String country = metadata.getCountry();
        StringBuilder meta = new StringBuilder();
        if (source != null && !source.isEmpty()) meta.append(source);
        if (country != null && !country.isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(country);
        }
        holder.sourceTextView.setText(meta);
        holder.sourceTextView.setVisibility(meta.length() == 0 ? View.GONE : View.VISIBLE);

        String imageUrl = metadata.getImageUrl();
        
        if (imageUrl != null) {
            String assetPath = "file:///android_asset/banner/" + imageUrl + ".png";
            Glide.with(holder.itemView.getContext())
                .load(assetPath)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .centerCrop()
                .transition(com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions.withCrossFade(250))
                .into(holder.imageView);
        } else {
            holder.imageView.setImageResource(R.drawable.ic_image_placeholder);
        }
        
        View premiumBadge = holder.itemView.findViewById(R.id.premium_badge);
        premiumBadge.setVisibility(metadata.isPremium() ? View.VISIBLE : View.GONE);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSeriesClick(series);
            }
        });
    }

    @Override
    public int getItemCount() {
        return seriesList != null ? seriesList.size() : 0;
    }

    /** Maps the 1–6 difficulty used in the content files to CEFR levels. */
    static String cefr(int difficulty) {
        String[] levels = {"A1", "A2", "B1", "B2", "C1", "C2"};
        if (difficulty >= 1 && difficulty <= levels.length) return levels[difficulty - 1];
        return "—";
    }

    public void updateSeries(List<Series> newSeriesList) {
        this.seriesList = newSeriesList;
        Log.d("SeriesAdapter", "Updated series count: " + (newSeriesList != null ? newSeriesList.size() : 0));
        notifyDataSetChanged();
    }

    static class SeriesViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleTextView;
        TextView accentTextView;
        TextView difficultyTextView;
        TextView countryTextView;
        TextView sourceTextView;

        SeriesViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.series_image);
            titleTextView = itemView.findViewById(R.id.series_title);
            accentTextView = itemView.findViewById(R.id.series_accent);
            difficultyTextView = itemView.findViewById(R.id.series_difficulty);
            countryTextView = itemView.findViewById(R.id.series_country);
            sourceTextView = itemView.findViewById(R.id.series_source);
        }
    }
} 