package com.haygiir.app.ui.chat;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.haygiir.app.data.model.ChatMessage;
import com.haygiir.app.databinding.ItemChatSessionBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChatSessionAdapter extends ListAdapter<ChatMessage, ChatSessionAdapter.SessionViewHolder> {

    private final OnSessionClickListener listener;

    public interface OnSessionClickListener {
        void onSessionClick(int sessionId);
        void onSessionDelete(int sessionId);
    }

    public ChatSessionAdapter(OnSessionClickListener listener) {
        super(new DiffUtil.ItemCallback<ChatMessage>() {
            @Override
            public boolean areItemsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
                return oldItem.getSessionId() == newItem.getSessionId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
                return oldItem.getContent().equals(newItem.getContent()) &&
                        oldItem.getTimestamp() == newItem.getTimestamp();
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChatSessionBinding binding = ItemChatSessionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SessionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class SessionViewHolder extends RecyclerView.ViewHolder {
        private final ItemChatSessionBinding binding;

        SessionViewHolder(ItemChatSessionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ChatMessage lastMessage) {
            binding.textViewLastMessage.setText(lastMessage.getContent());
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());
            binding.textViewTimestamp.setText(sdf.format(new Date(lastMessage.getTimestamp())));

            itemView.setOnClickListener(v -> listener.onSessionClick(lastMessage.getSessionId()));
            binding.buttonDelete.setOnClickListener(v -> listener.onSessionDelete(lastMessage.getSessionId()));
        }
    }
}