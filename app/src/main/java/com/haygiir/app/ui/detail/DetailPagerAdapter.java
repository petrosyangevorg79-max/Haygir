package com.haygiir.app.ui.detail;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.haygiir.app.data.model.Author;

public class DetailPagerAdapter extends FragmentStateAdapter {
    private final Author author;

    public DetailPagerAdapter(@NonNull Fragment fragment, Author author) {
        super(fragment);
        this.author = author;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                String birthDeath = author.getBirthYear() + " - " + (author.getDeathYear().isEmpty() ? "..." : author.getDeathYear());
                return BioFragment.newInstance(birthDeath, author.getFullBio(), author.getFamousQuote());
            case 1:
                return WorksFragment.newInstance(author.getMainWorks());
            case 2:
                return QuotesFragment.newInstance(author.getFamousQuote());
            default:
                return BioFragment.newInstance("", "", "");
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}