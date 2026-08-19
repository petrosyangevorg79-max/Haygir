package com.haygiir.app.ui.chat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.haygiir.app.R;
import com.haygiir.app.databinding.FragmentChatBinding;

public class ChatFragment extends Fragment {
    private FragmentChatBinding binding;
    private ChatViewModel viewModel;
    private ChatAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Handle system bar top inset for the toolbar only
        ViewCompat.setOnApplyWindowInsetsListener(binding.appBarLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return WindowInsetsCompat.CONSUMED;
        });

        // Handle keyboard (IME) inset so input stays visible above keyboard
        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutInput, (v, insets) -> {
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            
            // Use the maximum of keyboard or navigation bar height
            int bottomPadding = Math.max(imeInsets.bottom, systemBars.bottom);
            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    bottomPadding
            );

            // Clear any translation as we are now using padding for positioning
            v.setTranslationY(0);

            return insets;
        });

        setupToolbar();
        viewModel = new ViewModelProvider(requireActivity()).get(ChatViewModel.class);

        setupRecyclerView();
        observeViewModel();

        binding.buttonSend.setOnClickListener(v -> sendMessage());

        // Pre-fill if coming from AuthorDetail
        if (getArguments() != null) {
            String initialQuery = getArguments().getString("initialQuery");
            if (initialQuery != null && !initialQuery.isEmpty()) {
                binding.editTextMessage.setText(initialQuery);
                binding.editTextMessage.setSelection(initialQuery.length());
            }
        }
    }

    private void setupToolbar() {
        binding.toolbar.inflateMenu(R.menu.chat_menu);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_new_chat) {
                viewModel.startNewSession();
                Toast.makeText(getContext(), R.string.new_chat, Toast.LENGTH_SHORT).show();
                return true;
            } else if (item.getItemId() == R.id.action_chat_history) {
                androidx.navigation.Navigation.findNavController(requireView())
                        .navigate(R.id.action_navigation_chat_to_chatHistoryFragment);
                return true;
            }
            return false;
        });
    }

    private void setupRecyclerView() {
        adapter = new ChatAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true);
        binding.recyclerViewChat.setLayoutManager(layoutManager);
        binding.recyclerViewChat.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getMessages().observe(getViewLifecycleOwner(), messages -> {
            adapter.submitList(messages, () -> {
                if (messages != null && !messages.isEmpty()) {
                    binding.recyclerViewChat.scrollToPosition(messages.size() - 1);
                }
            });
            // Toggle empty state
            boolean isEmpty = messages == null || messages.isEmpty();
            binding.emptyStateView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.recyclerViewChat.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.buttonSend.setEnabled(!isLoading);
            binding.editTextMessage.setEnabled(!isLoading);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
                viewModel.clearError();
            }
        });
    }

    private void sendMessage() {
        String content = binding.editTextMessage.getText() != null
                ? binding.editTextMessage.getText().toString().trim()
                : "";
        if (!content.isEmpty()) {
            viewModel.sendMessage(content);
            binding.editTextMessage.setText("");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}