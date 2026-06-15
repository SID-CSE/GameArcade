package com.example.gamearcade;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ChatDialogFragment extends DialogFragment {

    private RecyclerView recyclerView;
    private EditText messageEditText;
    private Button sendButton;
    private MessageAdapter adapter;
    private final List<Message> messageList = new ArrayList<>();
    private ChatManager chatManager;

    // Use a simple constructor and init block for basic setup
    public ChatDialogFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Use a full-screen style for a better chat experience
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_DialogWhenLarge_NoActionBar);
        chatManager = new ChatManager();

        // Add initial welcome message from the ChatManager setup
        messageList.add(new Message("I'd be happy to help you ! \nWhat can I explain you about ?", false));
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Use your chat layout here
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        recyclerView = view.findViewById(R.id.messagesRecyclerView);
        messageEditText = view.findViewById(R.id.messageEditText);
        sendButton = view.findViewById(R.id.sendButton);

        // Setup RecyclerView
        adapter = new MessageAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true); // show messages from the bottom
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        sendButton.setOnClickListener(v -> sendMessage());

        return view;
    }

    private void sendMessage() {
        String userMessage = messageEditText.getText().toString().trim();
        if (userMessage.isEmpty()) return;

        // 1. Add user message and a temporary loading message
        messageList.add(new Message(userMessage, true));
        messageList.add(new Message("Thinking...", false));
        adapter.notifyItemRangeInserted(messageList.size() - 2, 2);
        recyclerView.scrollToPosition(messageList.size() - 1);

        messageEditText.setText(""); // Clear input

        // 2. Call the ChatManager (off the main thread)
        chatManager.sendMessage(userMessage, aiResponse -> {
            // 3. This callback runs on the main thread after the API call finishes

            // Remove the loading message
            messageList.remove(messageList.size() - 1);

            // Add the final AI response
            messageList.add(new Message(aiResponse, false));

            // Notify the adapter of the changes
            adapter.notifyDataSetChanged();
            recyclerView.scrollToPosition(messageList.size() - 1);
        });
    }
}