package com.haygiir.app.ui.favorites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.haygiir.app.R;
import com.haygiir.app.data.model.Author;
import com.haygiir.app.databinding.FragmentFavoritesBinding;
import com.haygiir.app.ui.catalog.AuthorAdapter;
import com.haygiir.app.ui.catalog.AuthorViewModel;

public class FavoritesFragment extends Fragment {
    private FragmentFavoritesBinding binding;
    private AuthorViewModel viewModel;
    private AuthorAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewCompat.setOnApplyWindowInsetsListener(binding.appBarLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(AuthorViewModel.class);
        setupRecyclerView();

        viewModel.getFavoriteAuthors().observe(getViewLifecycleOwner(), authors -> {
            if (authors != null && !authors.isEmpty()) {
                adapter.submitList(authors);
                binding.recyclerView.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
            } else {
                binding.recyclerView.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new AuthorAdapter(new AuthorAdapter.OnAuthorClickListener() {
            @Override
            public void onAuthorClick(Author author) {
                // FIX: navigate by destination ID, not by catalog-specific action
                Bundle bundle = new Bundle();
                bundle.putInt("authorId", author.getId());
                Navigation.findNavController(binding.getRoot())
                        .navigate(R.id.authorDetailFragment, bundle);
            }

            @Override
            public void onFavoriteClick(Author author) {
                author.setFavorite(false);
                viewModel.update(author);
            }
        });
        binding.recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerView.setAdapter(adapter);

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) { return false; }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                Author author = adapter.getCurrentList().get(viewHolder.getAdapterPosition());
                author.setFavorite(false);
                viewModel.update(author);
            }
        }).attachToRecyclerView(binding.recyclerView);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}