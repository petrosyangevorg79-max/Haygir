package com.haygiir.app.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.haygiir.app.R;
import com.haygiir.app.data.model.Author;
import com.haygiir.app.databinding.FragmentSearchBinding;
import com.haygiir.app.ui.catalog.AuthorAdapter;
import com.haygiir.app.ui.catalog.AuthorViewModel;

public class SearchFragment extends Fragment {
    private FragmentSearchBinding binding;
    private AuthorViewModel viewModel;
    private AuthorAdapter resultsAdapter;
    private SearchHistoryAdapter historyAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Top inset for status bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.searchBarContainer, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return WindowInsetsCompat.CONSUMED;
        });

        viewModel = new ViewModelProvider(this).get(AuthorViewModel.class);

        setupRecyclerViews();
        setupSearchInput();

        // Observe history
        viewModel.getSearchHistory().observe(getViewLifecycleOwner(),
                history -> historyAdapter.setHistoryList(history));

        // Observe search results
        viewModel.getSearchResults().observe(getViewLifecycleOwner(), authors -> {
            resultsAdapter.submitList(authors);
        });

        // Clear history button
        binding.clearHistoryButton.setOnClickListener(v -> viewModel.clearSearchHistory());
    }

    private void setupRecyclerViews() {
        // Results adapter (grid layout)
        resultsAdapter = new AuthorAdapter(new AuthorAdapter.OnAuthorClickListener() {
            @Override
            public void onAuthorClick(Author author) {
                viewModel.insertSearchHistory(author.getNameArmenian());
                Bundle bundle = new Bundle();
                bundle.putInt("authorId", author.getId());
                try {
                    Navigation.findNavController(requireView())
                            .navigate(R.id.authorDetailFragment, bundle);
                } catch (Exception ignored) {}
            }

            @Override
            public void onFavoriteClick(Author author) {
                author.setFavorite(!author.isFavorite());
                viewModel.update(author);
            }
        });
        binding.recyclerViewResults.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerViewResults.setAdapter(resultsAdapter);

        // History adapter
        historyAdapter = new SearchHistoryAdapter(query -> {
            binding.searchInput.setText(query);
            binding.searchInput.setSelection(query.length());
            viewModel.setSearchQuery(query);
            showResults();
        });
        binding.recyclerViewHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewHistory.setAdapter(historyAdapter);
    }

    private void setupSearchInput() {
        // IME search action
        binding.searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = binding.searchInput.getText().toString().trim();
                if (!query.isEmpty()) {
                    viewModel.insertSearchHistory(query);
                    viewModel.setSearchQuery(query);
                }
                return true;
            }
            return false;
        });

        // Live search as user types
        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                viewModel.setSearchQuery(query);
                if (query.isEmpty()) {
                    showHistory();
                    binding.clearSearchButton.setVisibility(View.GONE);
                } else {
                    showResults();
                    binding.clearSearchButton.setVisibility(View.VISIBLE);
                }
            }
        });

        // Clear button
        binding.clearSearchButton.setOnClickListener(v -> {
            binding.searchInput.setText("");
            showHistory();
        });
    }

    private void showResults() {
        binding.historySection.setVisibility(View.GONE);
        binding.recyclerViewResults.setVisibility(View.VISIBLE);
    }

    private void showHistory() {
        binding.historySection.setVisibility(View.VISIBLE);
        binding.recyclerViewResults.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}