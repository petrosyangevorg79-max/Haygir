package com.haygiir.app.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.haygiir.app.databinding.FragmentWorksBinding;

import java.util.Arrays;
import java.util.List;

public class WorksFragment extends Fragment {
    private static final String ARG_WORKS_STRING = "works_string";
    
    private FragmentWorksBinding binding;
    private String worksString;

    public WorksFragment() {
        // Required empty public constructor
    }

    public static WorksFragment newInstance(String worksString) {
        WorksFragment fragment = new WorksFragment();
        Bundle args = new Bundle();
        args.putString(ARG_WORKS_STRING, worksString);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            worksString = getArguments().getString(ARG_WORKS_STRING);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWorksBinding.inflate(inflater, container, false);
        
        if (worksString != null) {
            List<String> worksList = Arrays.asList(worksString.split(","));
            WorksAdapter adapter = new WorksAdapter();
            binding.recyclerViewWorks.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.recyclerViewWorks.setAdapter(adapter);
            adapter.setWorks(worksList);
        }

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}