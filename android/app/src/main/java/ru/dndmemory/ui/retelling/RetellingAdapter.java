package ru.dndmemory.ui.retelling;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.dndmemory.R;
import ru.dndmemory.data.local.entity.RetellingDraftRoom;
import ru.dndmemory.data.local.entity.RetellingRoom;
import ru.dndmemory.databinding.ItemRetellingBinding;
import ru.dndmemory.databinding.ItemRetellingDraftBinding;
import ru.dndmemory.ui.common.ViewUtils;
import ru.dndmemory.util.DateFormats;
import ru.dndmemory.util.WikiMarkdown;

/** Список опубликованных пересказов и отдельный адаптер для локальных черновиков. */
public class RetellingAdapter extends RecyclerView.Adapter<RetellingAdapter.RetellingHolder> {

    public interface Listener {
        void onRetellingClick(@NonNull RetellingRoom retelling);
    }

    /** Черновики: нажатие открывает редактор, крестик удаляет черновик. */
    public static class DraftAdapter extends RecyclerView.Adapter<DraftAdapter.DraftHolder> {

        public interface Listener {
            void onDraftClick(@NonNull RetellingDraftRoom draft);

            void onDraftDelete(@NonNull RetellingDraftRoom draft);
        }

        private final List<RetellingDraftRoom> items = new ArrayList<>();
        private final Listener listener;

        public DraftAdapter(@NonNull Listener listener) {
            this.listener = listener;
        }

        public void submitList(List<RetellingDraftRoom> list) {
            items.clear();
            if (list != null) {
                items.addAll(list);
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public DraftHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new DraftHolder(ItemRetellingDraftBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull DraftHolder holder, int position) {
            holder.bind(items.get(position));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        final class DraftHolder extends RecyclerView.ViewHolder {

            private final ItemRetellingDraftBinding binding;

            DraftHolder(@NonNull ItemRetellingDraftBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }

            void bind(@NonNull final RetellingDraftRoom draft) {
                binding.itemDraftTitle.setText(TextUtils.isEmpty(draft.title)
                        ? itemView.getContext().getString(R.string.retelling_edit_title_new)
                        : draft.title);
                binding.itemDraftUpdated.setText(itemView.getContext().getString(
                        R.string.retelling_edited, DateFormats.formatIso(draft.updatedAt)));
                itemView.setOnClickListener(v -> listener.onDraftClick(draft));
                binding.itemDraftDelete.setOnClickListener(v -> listener.onDraftDelete(draft));
            }
        }
    }

    private final List<RetellingRoom> items = new ArrayList<>();
    private final java.util.Map<String, String> chronicleNames = new java.util.HashMap<>();
    private final java.util.Map<String, String> chronicleDates = new java.util.HashMap<>();
    private final Listener listener;

    public RetellingAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitChronicles(java.util.Map<String, String> names, java.util.Map<String, String> dates) {
        chronicleNames.clear();
        chronicleDates.clear();
        if (names != null) chronicleNames.putAll(names);
        if (dates != null) chronicleDates.putAll(dates);
        sortItems();
        notifyDataSetChanged();
    }

    public void submitList(List<RetellingRoom> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        sortItems();
        notifyDataSetChanged();
    }

    private void sortItems() {
        items.sort((a, b) -> {
            String leftDate = chronicleDates.containsKey(a.chronicleId) ? chronicleDates.get(a.chronicleId) : a.sessionDate;
            String rightDate = chronicleDates.containsKey(b.chronicleId) ? chronicleDates.get(b.chronicleId) : b.sessionDate;
            int byDate = (rightDate == null ? "" : rightDate).compareTo(leftDate == null ? "" : leftDate);
            return byDate != 0 ? byDate : displayTitle(a).compareToIgnoreCase(displayTitle(b));
        });
    }

    private String displayTitle(RetellingRoom retelling) {
        String chronicle = chronicleNames.get(retelling.chronicleId);
        String title = TextUtils.isEmpty(retelling.title) ? "" : retelling.title;
        return TextUtils.isEmpty(chronicle) ? title : chronicle + ". " + title;
    }

    @NonNull
    @Override
    public RetellingHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new RetellingHolder(ItemRetellingBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RetellingHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    final class RetellingHolder extends RecyclerView.ViewHolder {

        private final ItemRetellingBinding binding;

        RetellingHolder(@NonNull ItemRetellingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull final RetellingRoom retelling) {
            Context context = itemView.getContext();
            String chronicleName = chronicleNames.get(retelling.chronicleId);
            String storyTitle = TextUtils.isEmpty(retelling.title)
                    ? context.getString(R.string.retelling_detail_title) : retelling.title;
            binding.itemRetellingTitle.setText(TextUtils.isEmpty(chronicleName) ? storyTitle : chronicleName + ". " + storyTitle);

            StringBuilder meta = new StringBuilder();
            meta.append(chronicleNames.getOrDefault(retelling.chronicleId, context.getString(R.string.retelling_no_chronicle)));
            if (!TextUtils.isEmpty(retelling.updatedByName)) {
                meta.append(" · ").append(context.getString(R.string.retelling_changed_by, retelling.updatedByName));
            }
            ViewUtils.setTextOrGone(binding.itemRetellingMeta, meta.toString());
            String chronicleDate = chronicleDates.get(retelling.chronicleId);
            if (!TextUtils.isEmpty(chronicleDate)) {
                binding.itemRetellingSnippet.setText(DateFormats.formatDate(chronicleDate));
                binding.itemRetellingSnippet.setTextSize(13);
                binding.itemRetellingSnippet.setTypeface(null, android.graphics.Typeface.NORMAL);
                binding.itemRetellingSnippet.setTextColor(android.graphics.Color.parseColor("#6B6259"));
                ViewUtils.show(binding.itemRetellingSnippet, true);
            } else if (!TextUtils.isEmpty(retelling.sessionDate)) {
                ViewUtils.show(binding.itemRetellingSnippet, false);
            }

            if (retelling.hasConflict()) {
                binding.itemRetellingStatus.setText(R.string.retelling_conflict);
                binding.itemRetellingStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.badge_conflict));
            } else if (retelling.dirty) {
                binding.itemRetellingStatus.setText(R.string.entity_dirty);
                binding.itemRetellingStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.badge_dirty));
            } else {
                binding.itemRetellingStatus.setText(R.string.retelling_published);
                binding.itemRetellingStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.badge_published));
            }

            itemView.setOnClickListener(v -> listener.onRetellingClick(retelling));
        }
    }
}
