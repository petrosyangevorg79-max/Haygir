package com.haygiir.app.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.haygiir.app.data.local.AppDatabase;
import com.haygiir.app.data.local.ChatMessageDao;
import com.haygiir.app.data.model.ChatMessage;
import com.haygiir.app.data.remote.ApiClient;
import com.haygiir.app.data.remote.ApiService;
import com.haygiir.app.data.remote.ChatRequest;
import com.haygiir.app.data.remote.ChatResponse;
import com.haygiir.app.utils.Constants;
import com.haygiir.app.utils.LiteratureManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;

public class ChatRepository {
    private final ChatMessageDao chatMessageDao;
    private final ApiService apiService;
    private final ExecutorService executorService;
    private final LiteratureManager literatureManager;

    public ChatRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        chatMessageDao = db.chatMessageDao();
        apiService = ApiClient.getApiService();
        executorService = Executors.newSingleThreadExecutor();
        literatureManager = new LiteratureManager(application);
    }

    public LiveData<List<ChatMessage>> getMessagesForSession(int sessionId) {
        return chatMessageDao.getMessagesForSession(sessionId);
    }

    public LiveData<List<ChatMessage>> getRecentSessions() {
        return chatMessageDao.getRecentSessions();
    }

    public LiveData<List<Integer>> getAllSessionIds() {
        return chatMessageDao.getAllSessionIds();
    }

    public void insertMessage(ChatMessage message) {
        executorService.execute(() -> chatMessageDao.insertMessage(message));
    }

    public void deleteSession(int sessionId) {
        executorService.execute(() -> chatMessageDao.deleteSession(sessionId));
    }

    public void clearAllChats() {
        executorService.execute(chatMessageDao::deleteAllMessages);
    }

    public int getNextSessionId() {
        // This is a simple way; in production use a more robust ID generation
        try {
            return chatMessageDao.getMaxSessionId() + 1;
        } catch (Exception e) {
            return 1;
        }
    }

    public Call<ChatResponse> getChatCompletion(String userMessage) {
        String context = literatureManager.getRelevantContext(userMessage);

        List<ChatRequest.Message> messages = new ArrayList<>();
        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("Դու հայ գրականության և մշակույթի ամենահմուտ փորձագետն ես։ ")
                .append("Խոսիր բացառապես մաքուր, գրագետ և բնական հայերենով (արևելահայերեն)։ ")
                .append("Բացարձակապես արգելվում է օգտագործել մեխանիկական թարգմանություններ կամ արհեստական կառուցվածքներ։ ")
                .append("Քո պատասխանները պետք է լինեն հարուստ, պատկերավոր և մշակութային շունչ ունենան։ ")
                .append("Եթե հարցը վերաբերում է հեղինակներին, տուր խորքային և հետաքրքիր տեղեկություններ։ ")
                .append("Խոսիր այնպես, ինչպես կխոսեր հայ լեզվաբանը կամ գրականագետը՝ պարզ, բայց վեհ։");

        if (context != null && !context.isEmpty()) {
            systemPrompt.append("\n\nՕգտագործիր հետևյալ տեղեկությունները գրականության դասագրքերից՝ հարցին ճիշտ պատասխանելու համար:\n\n")
                    .append(context);
        }

        messages.add(new ChatRequest.Message("system", systemPrompt.toString()));
        messages.add(new ChatRequest.Message("user", userMessage));

        ChatRequest request = new ChatRequest(Constants.AI_MODEL, messages);
        String authHeader = "Bearer " + Constants.API_KEY;
        return apiService.getChatCompletion(authHeader, request);
    }
}