package com.haygiir.app.ui.chat;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.haygiir.app.data.model.ChatMessage;
import com.haygiir.app.data.remote.ChatResponse;
import com.haygiir.app.data.repository.ChatRepository;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatViewModel extends AndroidViewModel {
    private final ChatRepository repository;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Integer> currentSessionId = new MutableLiveData<>();

    public ChatViewModel(@NonNull Application application) {
        super(application);
        repository = new ChatRepository(application);
        // Initialize with a new or last session
        startNewSession();
    }

    public void startNewSession() {
        new Thread(() -> {
            int nextId = repository.getNextSessionId();
            currentSessionId.postValue(nextId);
        }).start();
    }

    public void setSessionId(int sessionId) {
        currentSessionId.setValue(sessionId);
    }

    public LiveData<List<ChatMessage>> getMessages() {
        return Transformations.switchMap(currentSessionId, repository::getMessagesForSession);
    }

    public LiveData<List<ChatMessage>> getRecentSessions() {
        return repository.getRecentSessions();
    }

    public LiveData<List<Integer>> getAllSessions() {
        return repository.getAllSessionIds();
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void clearError() {
        error.setValue(null);
    }

    public void sendMessage(String content) {
        Integer sessionId = currentSessionId.getValue();
        if (sessionId == null) return;

        ChatMessage userMessage = new ChatMessage(content, true, System.currentTimeMillis(), sessionId);
        repository.insertMessage(userMessage);

        isLoading.setValue(true);
        repository.getChatCompletion(content).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(@NonNull Call<ChatResponse> call,
                                   @NonNull Response<ChatResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getChoices() != null
                        && !response.body().getChoices().isEmpty()) {
                    String aiContent = response.body().getChoices().get(0).getMessage().getContent();
                    repository.insertMessage(
                            new ChatMessage(aiContent, false, System.currentTimeMillis(), sessionId));
                } else {
                    String msg = "Սխալ " + response.code();
                    error.setValue(msg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ChatResponse> call, @NonNull Throwable t) {
                isLoading.setValue(false);
                error.setValue("Կապի խնդիր: " + t.getMessage());
            }
        });
    }

    public void deleteSession(int sessionId) {
        repository.deleteSession(sessionId);
        if (currentSessionId.getValue() != null && currentSessionId.getValue() == sessionId) {
            startNewSession();
        }
    }

    public void clearAllChats() {
        repository.clearAllChats();
        startNewSession();
    }
}