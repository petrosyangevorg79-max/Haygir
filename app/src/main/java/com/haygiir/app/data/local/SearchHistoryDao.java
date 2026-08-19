package com.haygiir.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.haygiir.app.data.model.SearchHistory;

import java.util.List;

@Dao
public interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC")
    LiveData<List<SearchHistory>> getAllHistory();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertHistory(SearchHistory history);

    @Query("DELETE FROM search_history")
    void clearHistory();
}