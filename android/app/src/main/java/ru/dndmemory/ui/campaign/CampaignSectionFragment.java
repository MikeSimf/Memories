package ru.dndmemory.ui.campaign;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.dndmemory.App;
import ru.dndmemory.R;
import ru.dndmemory.data.remote.dto.ChronicleDto;
import ru.dndmemory.data.remote.dto.MapDto;
import ru.dndmemory.data.remote.dto.QuestDto;
import ru.dndmemory.ui.common.CampaignHost;
import ru.dndmemory.ui.common.Nav;
import ru.dndmemory.ui.common.ViewUtils;

/** Вкладки «Хроника», «Квесты», «Карты» внутри общего пейджера кампании. */
public class CampaignSectionFragment extends Fragment {

    public static final String ARG_MODE = "mode";
    public static final String MODE_CHRONICLES = "chronicles";
    public static final String MODE_QUESTS = "quests";
    public static final String MODE_MAPS = "maps";

    private String mode;
    private String campaignId;
    private SwipeRefreshLayout refresh;
    private RecyclerView recycler;
    private SectionAdapter adapter;
    private FloatingActionButton add;

    public static CampaignSectionFragment newInstance(String mode) {
        CampaignSectionFragment fragment = new CampaignSectionFragment();
        Bundle args = new Bundle();
        args.putString(ARG_MODE, mode);
        fragment.setArguments(args);
        return fragment;
    }

    @Override public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mode = getArguments() == null ? MODE_CHRONICLES : getArguments().getString(ARG_MODE, MODE_CHRONICLES);
    }

    @Nullable @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        CampaignHost host = (CampaignHost) requireActivity();
        campaignId = host.campaignId();
        FrameLayout root = new FrameLayout(requireContext());
        refresh = new SwipeRefreshLayout(requireContext());
        recycler = new RecyclerView(requireContext());
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setPadding(16, 8, 16, 88);
        recycler.setClipToPadding(false);
        adapter = new SectionAdapter();
        recycler.setAdapter(adapter);
        refresh.addView(recycler);
        root.addView(refresh, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        add = new FloatingActionButton(requireContext());
        add.setImageResource(R.drawable.ic_add);
        add.setContentDescription(getString(R.string.action_add));
        FrameLayout.LayoutParams fabParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.BOTTOM);
        fabParams.setMargins(0, 0, 24, 24);
        root.addView(add, fabParams);
        refresh.setOnRefreshListener(this::load);
        add.setOnClickListener(v -> create());
        add.setVisibility(MODE_MAPS.equals(mode) ? View.GONE : View.VISIBLE);
        load();
        return root;
    }

    private void load() {
        refresh.setRefreshing(true);
        if (MODE_CHRONICLES.equals(mode)) {
            App.container(requireContext()).apiService().chronicles(campaignId).enqueue(new Callback<List<ChronicleDto>>() {
                @Override public void onResponse(@NonNull Call<List<ChronicleDto>> call, @NonNull Response<List<ChronicleDto>> response) {
                    List<Row> rows = new ArrayList<>();
                    if (response.body() != null) for (ChronicleDto item : response.body()) {
                        String sub = item.date == null ? "" : ru.dndmemory.util.DateFormats.formatFullDate(item.date);
                        if (item.description != null && !item.description.isEmpty()) sub = sub + (sub.isEmpty() ? "" : "\n") + item.description;
                        rows.add(new Row(item.name, sub, () -> Nav.openChronicle(requireContext(), campaignId, item.id)));
                    }
                    show(rows);
                }
                @Override public void onFailure(@NonNull Call<List<ChronicleDto>> call, @NonNull Throwable t) { stop(); }
            });
        } else if (MODE_QUESTS.equals(mode)) {
            App.container(requireContext()).apiService().quests(campaignId).enqueue(new Callback<List<QuestDto>>() {
                @Override public void onResponse(@NonNull Call<List<QuestDto>> call, @NonNull Response<List<QuestDto>> response) {
                    List<Row> rows = new ArrayList<>();
                    if (response.body() != null) for (QuestDto item : response.body()) {
                        rows.add(new Row(item.name, item.description == null ? "" : item.description,
                                () -> Nav.openQuest(requireContext(), campaignId, item.id)));
                    }
                    show(rows);
                }
                @Override public void onFailure(@NonNull Call<List<QuestDto>> call, @NonNull Throwable t) { stop(); }
            });
        } else {
            App.container(requireContext()).apiService().maps(campaignId).enqueue(new Callback<List<MapDto>>() {
                @Override public void onResponse(@NonNull Call<List<MapDto>> call, @NonNull Response<List<MapDto>> response) {
                    List<Row> rows = new ArrayList<>();
                    if (response.body() != null) for (MapDto item : response.body()) {
                        rows.add(new Row(item.name, "", () -> Nav.openMap(requireContext(), campaignId, item.id)));
                    }
                    show(rows);
                }
                @Override public void onFailure(@NonNull Call<List<MapDto>> call, @NonNull Throwable t) { stop(); }
            });
        }
    }

    private void stop() {
        if (getView() != null) refresh.setRefreshing(false);
    }

    private void show(List<Row> rows) {
        if (getView() == null) return;
        adapter.submit(rows);
        refresh.setRefreshing(false);
    }

    private void create() {
        if (MODE_CHRONICLES.equals(mode)) {
            LinearLayout box = new LinearLayout(requireContext());
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(24, 8, 24, 0);
            EditText name = new EditText(requireContext());
            name.setHint(R.string.chronicles_title);
            EditText description = new EditText(requireContext());
            description.setHint(R.string.chronicle_description);
            description.setMinLines(2);
            EditText date = new EditText(requireContext());
            date.setHint("2026-12-03");
            box.addView(name); box.addView(description); box.addView(date);
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.chronicles_title)
                    .setView(box)
                    .setPositiveButton(R.string.action_save, (d, w) -> {
                        Map<String, Object> body = new HashMap<>();
                        body.put("name", name.getText().toString().trim());
                        body.put("description", description.getText().toString().trim());
                        body.put("date", TextUtils.isEmpty(date.getText()) ? null : date.getText().toString().trim());
                        App.container(requireContext()).apiService().createChronicle(campaignId, body).enqueue(new Callback<ChronicleDto>() {
                            @Override public void onResponse(@NonNull Call<ChronicleDto> call, @NonNull Response<ChronicleDto> response) { load(); }
                            @Override public void onFailure(@NonNull Call<ChronicleDto> call, @NonNull Throwable t) { load(); }
                        });
                    })
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        } else if (MODE_QUESTS.equals(mode)) {
            LinearLayout box = new LinearLayout(requireContext());
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(24, 8, 24, 0);
            EditText name = new EditText(requireContext()); name.setHint(R.string.quest_name);
            EditText description = new EditText(requireContext()); description.setHint(R.string.quest_description); description.setMinLines(2);
            box.addView(name); box.addView(description);
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.quest_add)
                    .setView(box)
                    .setPositiveButton(R.string.action_save, (d, w) -> {
                        Map<String, Object> body = new HashMap<>();
                        body.put("name", name.getText().toString().trim());
                        body.put("description", description.getText().toString());
                        App.container(requireContext()).apiService().createQuest(campaignId, body).enqueue(new Callback<QuestDto>() {
                            @Override public void onResponse(@NonNull Call<QuestDto> call, @NonNull Response<QuestDto> response) { load(); }
                            @Override public void onFailure(@NonNull Call<QuestDto> call, @NonNull Throwable t) { load(); }
                        });
                    })
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        }
    }

    private String formatDate(String value) {
        String[] parts = value.length() >= 10 ? value.substring(0, 10).split("-") : new String[0];
        return parts.length == 3 ? parts[2] + "." + parts[1] + "." + parts[0] : value;
    }

    private static final class Row {
        final String title;
        final String subtitle;
        final Runnable click;
        Row(String title, String subtitle, Runnable click) { this.title = title; this.subtitle = subtitle; this.click = click; }
    }

    private final class SectionAdapter extends RecyclerView.Adapter<SectionAdapter.Holder> {
        private final List<Row> rows = new ArrayList<>();
        void submit(List<Row> items) { rows.clear(); rows.addAll(items); notifyDataSetChanged(); }
        @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            MaterialCardView card = new MaterialCardView(parent.getContext());
            card.setRadius(12 * getResources().getDisplayMetrics().density);
            RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            card.setLayoutParams(params);
            LinearLayout content = new LinearLayout(parent.getContext());
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(24, 18, 24, 18);
            TextView title = new TextView(parent.getContext()); title.setTextSize(17); title.setId(View.generateViewId());
            TextView subtitle = new TextView(parent.getContext()); subtitle.setTextSize(13); subtitle.setId(View.generateViewId());
            content.addView(title); content.addView(subtitle);
            card.addView(content);
            return new Holder(card, title, subtitle);
        }
        @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
            Row row = rows.get(position);
            holder.title.setText(row.title);
            holder.subtitle.setText(row.subtitle);
            holder.subtitle.setVisibility(TextUtils.isEmpty(row.subtitle) ? View.GONE : View.VISIBLE);
            holder.itemView.setOnClickListener(v -> row.click.run());
        }
        @Override public int getItemCount() { return rows.size(); }
        final class Holder extends RecyclerView.ViewHolder {
            final TextView title; final TextView subtitle;
            Holder(View itemView, TextView title, TextView subtitle) { super(itemView); this.title = title; this.subtitle = subtitle; }
        }
    }
}
