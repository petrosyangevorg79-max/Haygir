package com.haygiir.app.ui.catalog;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.haygiir.app.data.model.Author;
import com.haygiir.app.data.model.SearchHistory;
import com.haygiir.app.data.repository.AuthorRepository;

import java.util.List;

public class AuthorViewModel extends AndroidViewModel {
    private final AuthorRepository repository;
    private final LiveData<List<Author>> allAuthors;

    // Search with switchMap so there is exactly ONE observer, no leaks
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<Author>> searchResults; // Declared here

    public AuthorViewModel(@NonNull Application application) {
        super(application);
        // 1. Initialize the repository first
        repository = new AuthorRepository(application);
        allAuthors = repository.getAllAuthors();

        // 2. Initialize searchResults NOW that repository is guaranteed to be assigned
        searchResults = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return new MutableLiveData<>(null);
            }
            return repository.searchAuthors(query.trim());
        });
    }

    public LiveData<List<Author>> getAllAuthors() {
        return allAuthors;
    }

    public LiveData<List<Author>> getFavoriteAuthors() {
        return repository.getFavoriteAuthors();
    }

    /** Call this instead of searchAuthors() directly */
    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<List<Author>> getSearchResults() {
        return searchResults;
    }

    public void update(Author author) {
        repository.update(author);
    }

    public LiveData<List<SearchHistory>> getSearchHistory() {
        return repository.getSearchHistory();
    }

    public void insertSearchHistory(String query) {
        repository.insertSearchHistory(new SearchHistory(query, System.currentTimeMillis()));
    }

    public void clearSearchHistory() {
        repository.clearSearchHistory();
    }
}