package com.haygiir.app.ui.chat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.haygiir.app.databinding.FragmentChatHistoryBinding;

public class ChatHistoryFragment extends Fragment {
    private FragmentChatHistoryBinding binding;
    private ChatViewModel viewModel;
    private ChatSessionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChatHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewCompat.setOnApplyWindowInsetsListener(binding.appBarLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return WindowInsetsCompat.CONSUMED;
        });

        binding.toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        viewModel = new ViewModelProvider(requireActivity()).get(ChatViewModel.class);
        setupRecyclerView();
        observeViewModel();
    }

    private void setupRecyclerView() {
        adapter = new ChatSessionAdapter(new ChatSessionAdapter.OnSessionClickListener() {
            @Override
            public void onSessionClick(int sessionId) {
                viewModel.setSessionId(sessionId);
                Navigation.findNavController(requireView()).navigateUp();
            }

            @Override
            public void onSessionDelete(int sessionId) {
                viewModel.deleteSession(sessionId);
            }
        });
        binding.recyclerViewHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewHistory.setAdapter(adapter);
    }

    private void observeViewModel() {
        // Use a new method in ViewModel that returns the latest message of each session
        viewModel.getRecentSessions().observe(getViewLifecycleOwner(), sessions -> {
            adapter.submitList(sessions);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}