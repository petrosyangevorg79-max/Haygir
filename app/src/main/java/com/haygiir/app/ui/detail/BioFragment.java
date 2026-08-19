package com.haygiir.app.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.haygiir.app.databinding.FragmentBioBinding;

public class BioFragment extends Fragment {
    private static final String ARG_BIRTH_DEATH = "birth_death";
    private static final String ARG_FULL_BIO = "full_bio";
    private static final String ARG_FEATURED_QUOTE = "featured_quote";

    private FragmentBioBinding binding;
    private String birthDeath;
    private String fullBio;
    private String featuredQuote;

    public BioFragment() {
        // Required empty public constructor
    }

    public static BioFragment newInstance(String birthDeath, String fullBio, String featuredQuote) {
        BioFragment fragment = new BioFragment();
        Bundle args = new Bundle();
        args.putString(ARG_BIRTH_DEATH, birthDeath);
        args.putString(ARG_FULL_BIO, fullBio);
        args.putString(ARG_FEATURED_QUOTE, featuredQuote);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            birthDeath = getArguments().getString(ARG_BIRTH_DEATH);
            fullBio = getArguments().getString(ARG_FULL_BIO);
            featuredQuote = getArguments().getString(ARG_FEATURED_QUOTE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBioBinding.inflate(inflater, container, false);
        binding.textViewBirthDeath.setText(birthDeath);
        binding.textViewFullBio.setText(fullBio);
        binding.textViewFeaturedQuote.setText(featuredQuote);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}