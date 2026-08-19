package com.haygiir.app.ui.detail;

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

import com.bumptech.glide.Glide;
import com.google.android.material.tabs.TabLayoutMediator;
import com.haygiir.app.R;
import com.haygiir.app.data.model.Author;
import com.haygiir.app.databinding.FragmentAuthorDetailBinding;

public class AuthorDetailFragment extends Fragment {
    private FragmentAuthorDetailBinding binding;
    private AuthorDetailViewModel viewModel;
    private int authorId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            authorId = getArguments().getInt("authorId");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthorDetailBinding.inflate(inflater, container, false);

        viewModel = new ViewModelProvider(this).get(AuthorDetailViewModel.class);

        binding.toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        viewModel.getAuthorById(authorId).observe(getViewLifecycleOwner(), author -> {
            if (author != null) {
                setupUI(author);
            }
        });

        return binding.getRoot();
    }

    private void setupUI(Author author) {
        binding.collapsingToolbar.setTitle(author.getNameArmenian());
        
        Glide.with(this)
                .load(author.getImageUrl())
                .placeholder(R.drawable.ic_pomegranate)
                .error(R.drawable.ic_pomegranate)
                .centerCrop()
                .into(binding.imageViewAuthor);

        DetailPagerAdapter adapter = new DetailPagerAdapter(this, author);
        binding.viewPager.setAdapter(adapter);

        String[] tabTitles = new String[]{
                getString(R.string.biography),
                getString(R.string.works),
                getString(R.string.quotes)
        };

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            tab.setText(tabTitles[position]);
        }).attach();

        binding.fabAskAI.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("initialQuery", "Պատմիր ինձ " + author.getNameArmenian() + "-ի մասին:");
            Navigation.findNavController(v).navigate(R.id.action_authorDetailFragment_to_navigation_chat, bundle);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}