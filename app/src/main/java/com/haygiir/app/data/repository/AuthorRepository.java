package com.haygiir.app.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.haygiir.app.data.local.AppDatabase;
import com.haygiir.app.data.local.AuthorDao;
import com.haygiir.app.data.local.SearchHistoryDao;
import com.haygiir.app.data.model.Author;
import com.haygiir.app.data.model.SearchHistory;

import java.util.List;

public class AuthorRepository {
    private AuthorDao authorDao;
    private SearchHistoryDao searchHistoryDao;
    private LiveData<List<Author>> allAuthors;

    public AuthorRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        authorDao = db.authorDao();
        searchHistoryDao = db.searchHistoryDao();
        allAuthors = authorDao.getAllAuthors();
    }

    public LiveData<List<Author>> getAllAuthors() {
        return allAuthors;
    }

    public LiveData<List<Author>> getFavoriteAuthors() {
        return authorDao.getFavoriteAuthors();
    }

    public LiveData<Author> getAuthorById(int id) {
        return authorDao.getAuthorById(id);
    }

    public LiveData<List<Author>> searchAuthors(String query) {
        return authorDao.searchAuthors(query);
    }

    public void update(Author author) {
        AppDatabase.databaseWriteExecutor.execute(() -> authorDao.updateAuthor(author));
    }

    public LiveData<List<SearchHistory>> getSearchHistory() {
        return searchHistoryDao.getAllHistory();
    }

    public void insertSearchHistory(SearchHistory history) {
        AppDatabase.databaseWriteExecutor.execute(() -> searchHistoryDao.insertHistory(history));
    }

    public void clearSearchHistory() {
        AppDatabase.databaseWriteExecutor.execute(() -> searchHistoryDao.clearHistory());
    }
}