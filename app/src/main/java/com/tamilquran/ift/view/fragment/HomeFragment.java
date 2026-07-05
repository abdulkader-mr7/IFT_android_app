package com.tamilquran.ift.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tamilquran.ift.AppContainer;
import com.tamilquran.ift.R;
import com.tamilquran.ift.controller.NavigationController;
import com.tamilquran.ift.controller.ReadingHistoryController;
import com.tamilquran.ift.controller.SuraController;
import com.tamilquran.ift.model.Callback;
import com.tamilquran.ift.model.entity.SuraHeader;
import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.model.repository.QuranRepository;
import com.tamilquran.ift.utils.SuraNameHelper;
import com.tamilquran.ift.utils.SuraProgressHelper;
import com.tamilquran.ift.utils.VersePositionHelper;
import com.tamilquran.ift.view.activity.BaseDrawerActivity;
import com.tamilquran.ift.view.adapter.QuickLinkAdapter;
import com.tamilquran.ift.view.adapter.SuraListAdapter;
import com.tamilquran.ift.view.widget.ProgressChipView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends BaseFragment {

    private static final int[] QUICK_LINK_SURAS = {67, 32, 18, 36};

    private SuraController suraController;
    private NavigationController navigationController;
    private SuraListAdapter suraAdapter;
    private QuickLinkAdapter quickLinkAdapter;
    private LinearLayout lastReadContainer;
    private List<SuraHeader> suraHeaders = new ArrayList<>();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        QuranRepository repository = AppContainer.getInstance(requireContext()).getQuranRepository();
        suraController = new SuraController(repository);
        navigationController = new NavigationController(requireActivity());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        lastReadContainer = view.findViewById(R.id.lastReadContainer);

        PreferencesRepository.DisplaySettings displaySettings =
                AppContainer.getInstance(requireContext()).getQuranRepository()
                        .getPreferencesRepository().getDisplaySettings();

        RecyclerView suraRecyclerView = view.findViewById(R.id.suraRecyclerView);
        suraRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        suraAdapter = new SuraListAdapter(
                header -> navigationController.openSuraDetail(header.suraNo, 0),
                displaySettings.tamilFontSize
        );
        suraRecyclerView.addItemDecoration(
                new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        suraRecyclerView.setAdapter(suraAdapter);

        RecyclerView quickLinksRecycler = view.findViewById(R.id.quickLinksRecycler);
        quickLinksRecycler.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        quickLinkAdapter = new QuickLinkAdapter(
                suraNo -> navigationController.openSuraDetail(suraNo, 0));
        quickLinksRecycler.setAdapter(quickLinkAdapter);

        loadSuraHeaders();
        updateReadingHistoryChips();

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.main, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.quicksarch) {
                    navigationController.openDestination(R.id.nav_search, false);
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof BaseDrawerActivity) {
            ((BaseDrawerActivity) getActivity()).setToolbarTitle(getString(R.string.app_name));
        }
        updateReadingHistoryChips();
    }

    private void loadSuraHeaders() {
        suraController.loadSuraHeadersAsync(new Callback<List<SuraHeader>>() {
            @Override
            public void onResult(List<SuraHeader> headers) {
                if (!isAdded()) {
                    return;
                }
                suraHeaders = headers;
                suraAdapter.submitList(headers);
                quickLinkAdapter.submitList(buildQuickLinks(headers));
                updateReadingHistoryChips();
            }

            @Override
            public void onError(Throwable error) {
                if (isAdded()) {
                    Toast.makeText(requireContext(),
                            "Failed to load sura list", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private List<QuickLinkAdapter.QuickLinkItem> buildQuickLinks(List<SuraHeader> headers) {
        Map<Integer, SuraHeader> byNo = new HashMap<>();
        for (SuraHeader header : headers) {
            byNo.put(header.suraNo, header);
        }
        List<QuickLinkAdapter.QuickLinkItem> links = new ArrayList<>();
        for (int suraNo : QUICK_LINK_SURAS) {
            SuraHeader header = byNo.get(suraNo);
            if (header != null) {
                links.add(new QuickLinkAdapter.QuickLinkItem(
                        suraNo, suraNo + " · " + shortenName(header.name)));
            }
        }
        return links;
    }

    private String shortenName(String name) {
        if (name.length() <= 18) {
            return name;
        }
        return name.substring(0, 16) + "…";
    }

    private void updateReadingHistoryChips() {
        if (lastReadContainer == null) {
            return;
        }
        lastReadContainer.removeAllViews();
        List<ReadingHistoryController.HomeSlot> slots = suraController.getHomeReadingSlots();
        if (slots.isEmpty()) {
            addChip(lastReadContainer, getString(R.string.home_no_last_read), 0, 0, 0f, false, false);
            return;
        }
        Map<Integer, SuraHeader> byNo = new HashMap<>();
        for (SuraHeader header : suraHeaders) {
            byNo.put(header.suraNo, header);
        }
        for (ReadingHistoryController.HomeSlot slot : slots) {
            String label = buildSlotLabel(slot, byNo.get(slot.sura));
            SuraHeader header = byNo.get(slot.sura);
            float progress = header != null
                    ? SuraProgressHelper.computeFraction(
                            slot.sura, slot.listPosition, header.verseCount)
                    : 0f;
            addChip(lastReadContainer, label, slot.sura, slot.listPosition, progress,
                    true, slot.primary);
        }
    }

    private String buildSlotLabel(ReadingHistoryController.HomeSlot slot, SuraHeader header) {
        int ayah = VersePositionHelper.listPositionToAyah(slot.sura, slot.listPosition);
        String name = header != null
                ? SuraNameHelper.displayName(header.name)
                : ("ஸூரா " + slot.sura);
        if (ayah > 0) {
            return name + " " + slot.sura + ":" + ayah;
        }
        return name;
    }

    private void addChip(LinearLayout container, String label, int suraNo, int listPosition,
                         float progress, boolean clickable, boolean primary) {
        View chipRoot = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_reading_history_chip, container, false);
        ProgressChipView chip = (ProgressChipView) chipRoot;
        TextView chipText = chipRoot.findViewById(R.id.chipText);
        chipText.setText(label);
        chip.setProgress(progress);
        chip.setPrimary(primary);
        if (primary) {
            chipText.setTypeface(chipText.getTypeface(), android.graphics.Typeface.BOLD);
        }
        if (clickable && suraNo > 0) {
            chip.setOnClickListener(v ->
                    navigationController.openSuraDetailAtPosition(suraNo, listPosition));
        } else {
            chip.setAlpha(0.7f);
        }
        container.addView(chip);
    }
}
