package com.haygiir.app.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.haygiir.app.databinding.FragmentQuotesBinding;

import java.util.ArrayList;
import java.util.List;

public class QuotesFragment extends Fragment {
    private static final String ARG_FEATURED_QUOTE = "featured_quote";

    private FragmentQuotesBinding binding;
    private String featuredQuote;

    public QuotesFragment() {
        // Required empty public constructor
    }

    public static QuotesFragment newInstance(String featuredQuote) {
        QuotesFragment fragment = new QuotesFragment();
        Bundle args = new Bundle();
        args.putString(ARG_FEATURED_QUOTE, featuredQuote);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            featuredQuote = getArguments().getString(ARG_FEATURED_QUOTE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQuotesBinding.inflate(inflater, container, false);
        
        List<String> quotesList = new ArrayList<>();
        if (featuredQuote != null) {
            quotesList.add(featuredQuote);
        }
        // In a real app, we'd have more quotes from the DB
        
        QuotesAdapter adapter = new QuotesAdapter();
        binding.recyclerViewQuotes.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewQuotes.setAdapter(adapter);
        adapter.setQuotes(quotesList);

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}