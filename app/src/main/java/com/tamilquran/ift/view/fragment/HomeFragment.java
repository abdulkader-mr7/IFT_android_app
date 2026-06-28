package com.tamilquran.ift.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.MenuProvider;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tamilquran.ift.AppContainer;
import com.tamilquran.ift.R;
import com.tamilquran.ift.controller.NavigationController;
import com.tamilquran.ift.controller.SuraController;
import com.tamilquran.ift.model.Callback;
import com.tamilquran.ift.model.entity.SuraHeader;
import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.model.repository.QuranRepository;
import com.tamilquran.ift.utils.VersePositionHelper;
import com.tamilquran.ift.view.activity.BaseDrawerActivity;
import com.tamilquran.ift.view.adapter.QuickLinkAdapter;
import com.tamilquran.ift.view.adapter.SuraListAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends BaseFragment {

    private static final int[] QUICK_LINK_SURAS = {1, 2, 18, 36, 67, 112};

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

        BottomNavigationView bottomNav = view.findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.bottom_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.bottom_home) {
                return true;
            }
            if (id == R.id.bottom_search) {
                navigationController.openDestination(R.id.nav_search, false);
                return true;
            }
            if (id == R.id.bottom_favourite) {
                navigationController.openDestination(R.id.nav_favourite, false);
                return true;
            }
            if (id == R.id.bottom_books) {
                navigationController.openDestination(R.id.nav_book1, false);
                return true;
            }
            if (id == R.id.bottom_settings) {
                navigationController.openDestination(R.id.nav_settings, false);
                return true;
            }
            return false;
        });

        loadSuraHeaders();
        updateLastReadChip();

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.main, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.quicksarch) {
                    showQuickGotoDialog();
                    return true;
                }
                if (id == R.id.gotobookmark) {
                    openLastBookmark();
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
        updateLastReadChip();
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
                updateLastReadChip();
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

    private void updateLastReadChip() {
        if (lastReadContainer == null) {
            return;
        }
        lastReadContainer.removeAllViews();
        int[] lastRead = suraController.getLastRead();
        if (lastRead[0] == 0) {
            addChip(lastReadContainer, getString(R.string.home_no_last_read), 0, false);
            return;
        }
        String label = "ஸூரா " + lastRead[0];
        for (SuraHeader header : suraHeaders) {
            if (header.suraNo == lastRead[0]) {
                int ayah = VersePositionHelper.listPositionToAyah(lastRead[0], lastRead[1]);
                if (ayah > 0) {
                    label = header.name + " " + lastRead[0] + ":" + ayah;
                } else {
                    label = header.name;
                }
                break;
            }
        }
        addChip(lastReadContainer, label, lastRead[0], true);
    }

    private void addChip(LinearLayout container, String label, int suraNo, boolean clickable) {
        TextView chip = (TextView) LayoutInflater.from(requireContext())
                .inflate(R.layout.item_quick_link_chip, container, false);
        chip.setText(label);
        if (clickable && suraNo > 0) {
            int position = suraController.getLastRead()[1];
            chip.setOnClickListener(v ->
                    navigationController.openSuraDetail(suraNo, position));
        } else {
            chip.setAlpha(0.7f);
        }
        container.addView(chip);
    }

    private void showQuickGotoDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.alert_dialog_text_entry, null, false);
        EditText suraInput = dialogView.findViewById(R.id.surano);
        EditText ayahInput = dialogView.findViewById(R.id.ayahno);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.menu_enter_sura_ayah)
                .setView(dialogView)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    SuraController.QuickGotoResult result = suraController.validateQuickGoto(
                            suraInput.getText().toString(),
                            ayahInput.getText().toString()
                    );
                    if (!result.valid) {
                        Toast.makeText(requireContext(), result.error, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    navigationController.openSuraDetail(result.sura, result.ayah);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void openLastBookmark() {
        int[] lastRead = suraController.getLastRead();
        if (lastRead[0] == 0) {
            Toast.makeText(requireContext(), R.string.no_bookmark, Toast.LENGTH_LONG).show();
            return;
        }
        navigationController.openSuraDetail(lastRead[0], lastRead[1]);
    }
}
