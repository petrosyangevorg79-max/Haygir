package com.haygiir.app.ui.chat;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.haygiir.app.R;
import com.haygiir.app.data.model.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class ChatAdapter extends ListAdapter<ChatMessage, ChatAdapter.ChatViewHolder> {

    protected ChatAdapter() {
        super(new DiffUtil.ItemCallback<ChatMessage>() {
            @Override
            public boolean areItemsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
                return oldItem.getContent().equals(newItem.getContent()) &&
                        oldItem.getTimestamp() == newItem.getTimestamp();
            }
        });
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = getItem(position);
        // Show avatar only if AI message AND previous message was user (or first AI message)
        boolean showAvatar = !message.isUser();
        if (position > 0) {
            ChatMessage prev = getItem(position - 1);
            showAvatar = !message.isUser() && prev.isUser();
        }
        holder.bind(message, showAvatar);
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView textViewMessage;
        TextView textViewTime;
        MaterialCardView cardMessage;
        LinearLayout messageRow;
        CircleImageView avatarImage;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewMessage = itemView.findViewById(R.id.textViewMessage);
            textViewTime = itemView.findViewById(R.id.textViewTime);
            cardMessage = itemView.findViewById(R.id.cardMessage);
            messageRow = itemView.findViewById(R.id.messageRow);
            avatarImage = itemView.findViewById(R.id.avatarImage);
        }

        public void bind(ChatMessage message, boolean showAvatar) {
            textViewMessage.setText(message.getContent());

            // Format timestamp
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            textViewTime.setText(sdf.format(new Date(message.getTimestamp())));

            LinearLayout.LayoutParams cardParams = (LinearLayout.LayoutParams) cardMessage.getLayoutParams();

            if (message.isUser()) {
                // User bubble: right-aligned, deep red
                messageRow.setGravity(Gravity.END);
                avatarImage.setVisibility(View.GONE);
                cardMessage.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.deep_red));
                textViewMessage.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                cardParams.gravity = Gravity.END;
                // Adjust corner radius to look like speech bubble
                cardMessage.setShapeAppearanceModel(
                        cardMessage.getShapeAppearanceModel().toBuilder()
                                .setAllCornerSizes(18f)
                                .setTopRightCornerSize(4f)
                                .build());

                // Timestamp right-aligned
                LinearLayout.LayoutParams timeParams = (LinearLayout.LayoutParams) textViewTime.getLayoutParams();
                timeParams.gravity = Gravity.END;
                timeParams.setMarginStart(0);
                textViewTime.setLayoutParams(timeParams);

            } else {
                // AI bubble: left-aligned, parchment dark
                messageRow.setGravity(Gravity.START);
                avatarImage.setVisibility(showAvatar ? View.VISIBLE : View.INVISIBLE);
                cardMessage.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.parchment_dark));
                textViewMessage.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.deep_red));
                cardParams.gravity = Gravity.START;
                cardMessage.setShapeAppearanceModel(
                        cardMessage.getShapeAppearanceModel().toBuilder()
                                .setAllCornerSizes(18f)
                                .setTopLeftCornerSize(4f)
                                .build());

                // Timestamp left-aligned with avatar margin
                LinearLayout.LayoutParams timeParams = (LinearLayout.LayoutParams) textViewTime.getLayoutParams();
                timeParams.gravity = Gravity.START;
                timeParams.setMarginStart(36);
                textViewTime.setLayoutParams(timeParams);
            }
            cardMessage.setLayoutParams(cardParams);
        }
    }
}