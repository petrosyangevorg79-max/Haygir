package com.haygiir.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.haygiir.app.data.model.ChatMessage;

import java.util.List;

@Dao
public interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    LiveData<List<ChatMessage>> getMessagesForSession(int sessionId);

    @Query("SELECT * FROM chat_messages WHERE id IN (SELECT MAX(id) FROM chat_messages GROUP BY sessionId) ORDER BY timestamp DESC")
    LiveData<List<ChatMessage>> getRecentSessions();

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    LiveData<List<ChatMessage>> getAllMessages();

    @Query("SELECT DISTINCT sessionId FROM chat_messages ORDER BY timestamp DESC")
    LiveData<List<Integer>> getAllSessionIds();

    @Insert
    void insertMessage(ChatMessage message);

    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId")
    void deleteSession(int sessionId);

    @Query("DELETE FROM chat_messages")
    void deleteAllMessages();

    @Query("SELECT MAX(sessionId) FROM chat_messages")
    int getMaxSessionId();
}