package com.haygiir.app.ui.catalog;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.haygiir.app.R;
import com.haygiir.app.data.model.Author;
import com.haygiir.app.databinding.ItemAuthorCardBinding;

public class AuthorAdapter extends ListAdapter<Author, AuthorAdapter.AuthorViewHolder> {

    private final OnAuthorClickListener listener;

    public interface OnAuthorClickListener {
        void onAuthorClick(Author author);
        void onFavoriteClick(Author author);
    }

    public AuthorAdapter(OnAuthorClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Author> DIFF_CALLBACK = new DiffUtil.ItemCallback<Author>() {
        @Override
        public boolean areItemsTheSame(@NonNull Author oldItem, @NonNull Author newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Author oldItem, @NonNull Author newItem) {
            // Compare all relevant fields to detect changes
            return oldItem.isFavorite() == newItem.isFavorite() &&
                    oldItem.getNameArmenian().equals(newItem.getNameArmenian()) &&
                    oldItem.getPeriod().equals(newItem.getPeriod()) &&
                    oldItem.getImageUrl().equals(newItem.getImageUrl());
        }
    };

    @NonNull
    @Override
    public AuthorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAuthorCardBinding binding = ItemAuthorCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new AuthorViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AuthorViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class AuthorViewHolder extends RecyclerView.ViewHolder {
        private final ItemAuthorCardBinding binding;

        AuthorViewHolder(ItemAuthorCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Author author, OnAuthorClickListener listener) {
            binding.authorName.setText(author.getNameArmenian());
            binding.authorYears.setText(author.getBirthYear() + " - " + author.getDeathYear());
            binding.authorPeriod.setText(author.getPeriod());

            Glide.with(binding.authorImage.getContext())
                    .load(author.getImageUrl())
                    .placeholder(R.drawable.ic_pomegranate)
                    .error(R.drawable.ic_pomegranate)
                    .centerCrop()
                    .into(binding.authorImage);

            // Update favorite star icon and color
            if (author.isFavorite()) {
                binding.favoriteButton.setImageResource(R.drawable.ic_star_filled);
                binding.favoriteButton.setColorFilter(binding.getRoot().getContext().getColor(R.color.gold));
            } else {
                binding.favoriteButton.setImageResource(R.drawable.ic_star_border);
                binding.favoriteButton.setColorFilter(binding.getRoot().getContext().getColor(R.color.gray));
            }

            binding.getRoot().setOnClickListener(v -> listener.onAuthorClick(author));
            binding.favoriteButton.setOnClickListener(v -> {
                // We don't toggle here to avoid double-toggling with the listener
                // The fragment will handle the update and the ListAdapter will re-bind
                listener.onFavoriteClick(author);
            });
        }
    }
}