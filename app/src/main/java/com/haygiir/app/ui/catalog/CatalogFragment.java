package com.haygiir.app.ui.catalog;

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

import com.haygiir.app.R;
import com.haygiir.app.data.model.Author;
import com.haygiir.app.databinding.FragmentCatalogBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CatalogFragment extends Fragment {
    private FragmentCatalogBinding binding;
    private AuthorViewModel viewModel;
    private AuthorAdapter adapter;
    private List<Author> allAuthorsList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCatalogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Push the AppBar below the status bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.appBarLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(AuthorViewModel.class);
        setupRecyclerView();
        setupFilters();

        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.getAllAuthors().observe(getViewLifecycleOwner(), authors -> {
            binding.progressBar.setVisibility(View.GONE);
            if (authors != null) {
                allAuthorsList = authors;
                applyFilter(binding.filterChipGroup.getCheckedChipId());
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new AuthorAdapter(new AuthorAdapter.OnAuthorClickListener() {
            @Override
            public void onAuthorClick(Author author) {
                Bundle bundle = new Bundle();
                bundle.putInt("authorId", author.getId());
                Navigation.findNavController(binding.getRoot())
                        .navigate(R.id.action_catalogFragment_to_authorDetailFragment, bundle);
            }

            @Override
            public void onFavoriteClick(Author author) {
                author.setFavorite(!author.isFavorite());
                viewModel.update(author);
            }
        });
        binding.recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupFilters() {
        binding.filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                applyFilter(checkedIds.get(0));
            }
        });
    }

    private void applyFilter(int chipId) {
        if (allAuthorsList == null) return;
        List<Author> filteredList;
        if (chipId == R.id.chipClassical) {
            filteredList = allAuthorsList.stream()
                    .filter(a -> a.getPeriod().contains("Դասական")).collect(Collectors.toList());
        } else if (chipId == R.id.chipSoviet) {
            filteredList = allAuthorsList.stream()
                    .filter(a -> a.getPeriod().contains("Խորհրդային")).collect(Collectors.toList());
        } else if (chipId == R.id.chipModern) {
            filteredList = allAuthorsList.stream()
                    .filter(a -> a.getPeriod().contains("Ժամանակակից")).collect(Collectors.toList());
        } else if (chipId == R.id.chipMedieval) {
            filteredList = allAuthorsList.stream()
                    .filter(a -> a.getPeriod().contains("Միջնադար")).collect(Collectors.toList());
        } else {
            filteredList = allAuthorsList;
        }
        adapter.submitList(filteredList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}