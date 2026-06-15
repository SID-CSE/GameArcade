package com.example.gamearcade;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_USER = 1;
    private static final int VIEW_TYPE_AI = 2;
    private final List<Message> messages;

    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).isUser() ? VIEW_TYPE_USER : VIEW_TYPE_AI;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_USER) {
            View view = inflater.inflate(R.layout.item_message_user, parent, false);
            return new UserMessageViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_message_ai, parent, false);
            return new AiMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messages.get(position);
        if (holder.getItemViewType() == VIEW_TYPE_USER) {
            ((UserMessageViewHolder) holder).bind(message);
        } else {
            ((AiMessageViewHolder) holder).bind(message);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    // ViewHolder for User Messages
    static class UserMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        public UserMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            // Replace with the ID of the TextView in your user message layout
            messageText = itemView.findViewById(R.id.userMessageTextView);
        }
        public void bind(Message message) {
            messageText.setText(message.getText());
        }
    }

    // ViewHolder for AI Messages
    static class AiMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        public AiMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            // Replace with the ID of the TextView in your AI message layout
            messageText = itemView.findViewById(R.id.aiMessageTextView);
        }
        public void bind(Message message) {
            messageText.setText(message.getText());
        }
    }
}
