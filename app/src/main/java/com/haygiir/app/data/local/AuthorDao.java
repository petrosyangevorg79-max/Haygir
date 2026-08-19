package com.haygiir.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.haygiir.app.data.model.Author;

import java.util.List;

@Dao
public interface AuthorDao {
    @Query("SELECT * FROM authors")
    LiveData<List<Author>> getAllAuthors();

    @Query("SELECT * FROM authors WHERE isFavorite = 1")
    LiveData<List<Author>> getFavoriteAuthors();

    @Query("SELECT * FROM authors WHERE id = :id")
    LiveData<Author> getAuthorById(int id);

    @Query("SELECT * FROM authors WHERE nameArmenian LIKE '%' || :searchQuery || '%' OR nameTransliterated LIKE '%' || :searchQuery || '%'")
    LiveData<List<Author>> searchAuthors(String searchQuery);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Author> authors);

    @Update
    void updateAuthor(Author author);
}