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
import com.disney.marvelapp.models.Comic;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class ComicAdapter extends RecyclerView.Adapter<ComicAdapter.ComicViewHolder> {

    private final Context context;
    private final List<Comic> comicList;

    public ComicAdapter(Context context, List<Comic> comicList) {
        this.context = context;
        this.comicList = comicList != null ? comicList : new ArrayList<>();
    }

    @NonNull
    @Override
    public ComicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comic, parent, false);
        return new ComicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComicViewHolder holder, int position) {
        Comic comic = comicList.get(position);
        holder.bind(comic);
    }

    @Override
    public int getItemCount() {
        return comicList.size();
    }

    public void updateList(List<Comic> newList) {
        this.comicList.clear();
        this.comicList.addAll(newList);
        notifyDataSetChanged();
    }

    static class ComicViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivComicImage;
        private final TextView tvComicTitle;
        private final TextView tvComicDescription;
        private final TextView tvReleaseDate;

        public ComicViewHolder(@NonNull View itemView) {
            super(itemView);
            ivComicImage = itemView.findViewById(R.id.ivComicImage);
            tvComicTitle = itemView.findViewById(R.id.tvComicTitle);
            tvComicDescription = itemView.findViewById(R.id.tvComicDescription);
            tvReleaseDate = itemView.findViewById(R.id.tvReleaseDate);
        }

        public void bind(Comic comic) {
            tvComicTitle.setText(comic.getTitle());
            tvComicDescription.setText(comic.getDescription());

            if (comic.getReleaseDate() != null && !comic.getReleaseDate().isEmpty()) {
                tvReleaseDate.setText(comic.getReleaseDate());
                tvReleaseDate.setVisibility(View.VISIBLE);
            } else {
                tvReleaseDate.setVisibility(View.GONE);
            }

            if (comic.getThumbnailUrl() != null && !comic.getThumbnailUrl().isEmpty()) {
                Picasso.get()
                        .load(comic.getThumbnailUrl())
                        .placeholder(R.drawable.placeholder_hero)
                        .error(R.drawable.placeholder_hero)
                        .fit()
                        .centerCrop()
                        .into(ivComicImage);
            } else {
                ivComicImage.setImageResource(R.drawable.placeholder_hero);
            }
        }
    }
}