package com.disney.marvelapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.disney.marvelapp.R;
import com.disney.marvelapp.models.Hero;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class HeroAdapter extends RecyclerView.Adapter<HeroAdapter.HeroViewHolder> {

    private final List<Hero> heroList;
    private final OnHeroClickListener listener;

    public interface OnHeroClickListener {
        void onHeroClick(Hero hero);
    }

    public HeroAdapter(Context context, List<Hero> heroList, OnHeroClickListener listener) {
        this.heroList = heroList != null ? heroList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public HeroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hero, parent, false);
        return new HeroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HeroViewHolder holder, int position) {
        Hero hero = heroList.get(position);
        holder.bind(hero);
    }

    @Override
    public int getItemCount() {
        return heroList.size();
    }

    public void updateList(List<Hero> newList) {
        this.heroList.clear();
        this.heroList.addAll(newList);
        notifyDataSetChanged();
    }

    public void addHero(Hero hero) {
        heroList.add(hero);
        notifyItemInserted(heroList.size() - 1);
    }

    public void clear() {
        heroList.clear();
        notifyDataSetChanged();
    }

    class HeroViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivHeroImage;
        private final TextView tvHeroName;
        private final TextView tvHeroDescription;
        private final TextView tvPowerStats;

        public HeroViewHolder(@NonNull View itemView) {
            super(itemView);
            ivHeroImage = itemView.findViewById(R.id.ivHeroImage);
            tvHeroName = itemView.findViewById(R.id.tvHeroName);
            tvHeroDescription = itemView.findViewById(R.id.tvHeroDescription);
            tvPowerStats = itemView.findViewById(R.id.tvPowerStats);
        }

        public void bind(Hero hero) {
            tvHeroName.setText(hero.getName());
            tvHeroDescription.setText(hero.getGeneratedDescription());

            if (hero.getIntelligence() != null && !hero.getIntelligence().equals("0")) {
                int totalPower = hero.getTotalPower();
                String powerStats = "Poder: " + totalPower;
                tvPowerStats.setText(powerStats);
                tvPowerStats.setVisibility(View.VISIBLE);

                if (totalPower > 400) {
                    tvPowerStats.setTextColor(itemView.getContext().getResources().getColor(R.color.marvel_red));
                } else if (totalPower > 300) {
                    tvPowerStats.setTextColor(itemView.getContext().getResources().getColor(R.color.marvel_gold));
                } else {
                    tvPowerStats.setTextColor(itemView.getContext().getResources().getColor(R.color.marvel_white));
                }
            } else {
                tvPowerStats.setVisibility(View.GONE);
            }

            if (hero.getImageUrl() != null && !hero.getImageUrl().isEmpty()) {
                Picasso.get()
                        .load(hero.getImageUrl())
                        .placeholder(R.drawable.placeholder_hero)
                        .error(R.drawable.placeholder_hero)
                        .fit()
                        .centerCrop()
                        .into(ivHeroImage);
            } else {
                ivHeroImage.setImageResource(R.drawable.placeholder_hero);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHeroClick(hero);
                }
            });
        }
    }
}