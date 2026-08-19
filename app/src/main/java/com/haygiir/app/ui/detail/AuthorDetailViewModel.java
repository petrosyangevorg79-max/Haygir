package com.haygiir.app.ui.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.haygiir.app.data.model.Author;
import com.haygiir.app.data.repository.AuthorRepository;

public class AuthorDetailViewModel extends AndroidViewModel {
    private final AuthorRepository repository;

    public AuthorDetailViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthorRepository(application);
    }

    public LiveData<Author> getAuthorById(int id) {
        return repository.getAuthorById(id);
    }

    public void toggleFavorite(Author author) {
        author.setFavorite(!author.isFavorite());
        repository.update(author);
    }
}