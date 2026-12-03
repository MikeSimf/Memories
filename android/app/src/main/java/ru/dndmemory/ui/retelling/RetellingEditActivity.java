package ru.dndmemory.ui.retelling;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import ru.dndmemory.App;
import ru.dndmemory.AppContainer;
import ru.dndmemory.R;
import ru.dndmemory.data.local.entity.EntityRoom;
import ru.dndmemory.data.local.entity.RetellingDraftRoom;
import ru.dndmemory.data.model.EntityType;
import ru.dndmemory.databinding.ActivityRetellingEditBinding;
import ru.dndmemory.ui.common.ErrorMessages;
import ru.dndmemory.ui.common.Extras;
import ru.dndmemory.ui.common.NameIndex;
import ru.dndmemory.ui.common.Nav;
import ru.dndmemory.ui.common.ViewModelFactory;
import ru.dndmemory.ui.common.ViewUtils;
import ru.dndmemory.ui.common.WikiLinkEditor;
import ru.dndmemory.data.remote.dto.ChronicleDto;
import ru.dndmemory.util.AppExecutors;
import ru.dndmemory.util.DateFormats;
import ru.dndmemory.util.WikiMarkdown;

/**
 * Редактор пересказа с предпросмотром разметки. Кнопка «Опубликовать» —
 * единственный путь, которым черновик покидает устройство.
 */
public class RetellingEditActivity extends ru.dndmemory.ui.common.BottomNavActivity {

    private ActivityRetellingEditBinding binding;
    private RetellingEditViewModel viewModel;
    private String campaignId;
    private boolean creating;
    private boolean previewShown;

    private NameIndex nameIndex = NameIndex.of(null);
    private List<EntityRoom> heroes = new ArrayList<>();
    private final List<ChronicleDto> chronicles = new ArrayList<>();
    private String selectedChronicleId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRetellingEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        campaignId = getIntent() == null ? null : getIntent().getStringExtra(Extras.CAMPAIGN_ID);
        String draftId = getIntent() == null ? null : getIntent().getStringExtra(Extras.DRAFT_ID);
        String retellingId = getIntent() == null ? null : getIntent().getStringExtra(Extras.RETELLING_ID);
        creating = getIntent() != null && getIntent().getBooleanExtra(Extras.CREATE_NEW, false);
        if (campaignId == null) {
            finish();
            return;
        }

        AppContainer container = App.container(this);
        viewModel = new ViewModelProvider(this, ViewModelFactory.of(
                () -> new RetellingEditViewModel(container.retellingRepository(),
                        container.entityRepository(), AppExecutors.get())))
                .get(RetellingEditViewModel.class);
        viewModel.start(campaignId, draftId, retellingId, creating);

        setSupportActionBar(binding.retellingEditToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(creating || retellingId == null
                    ? R.string.retelling_edit_title_new : R.string.retelling_edit_title_edit);
        }

        // Ввод ссылок: «[[» сразу закрывается, после трёх букв — подсказки.
        WikiLinkEditor.attach(binding.retellingEditBodyInput, () -> nameIndex.names());

        binding.retellingEditChronicleInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(android.text.Editable s) {
                selectedChronicleId = null;
                showChronicleSuggestions(s == null ? "" : s.toString());
            }
        });
        loadChronicles();
        binding.retellingEditSaveDraft.setOnClickListener(v -> {
            collect();
            viewModel.saveDraft();
        });
        binding.retellingEditPublish.setOnClickListener(v -> {
            collect();
            if (TextUtils.isEmpty(text(binding.retellingEditTitleInput.getText()))
                    || TextUtils.isEmpty(text(binding.retellingEditBodyInput.getText()))) {
                ViewUtils.toast(this, R.string.error_required);
                return;
            }
            viewModel.publish();
        });
        binding.retellingEditPreviewToggle.setOnClickListener(v -> togglePreview());
        binding.retellingFormatBold.setOnClickListener(v -> wrapSelection("<b>", "</b>"));
        binding.retellingFormatItalic.setOnClickListener(v -> wrapSelection("<i>", "</i>"));
        binding.retellingFormatIndent.setOnClickListener(v -> wrapSelection("<p style=\"text-indent:2em\">", "</p>"));
        binding.retellingFormatQuote.setOnClickListener(v -> wrapSelection("<blockquote>", "</blockquote>"));
        binding.retellingFormatHeading.setOnClickListener(v -> wrapSelection("<h2>", "</h2>"));

        observe();
    }

    private void observe() {
        viewModel.state().observe(this, state -> {
            if (state == null) {
                return;
            }
            nameIndex = state.nameIndex;
            heroes = state.heroes;

            RetellingDraftRoom draft = state.draft;
            binding.retellingEditTitleInput.setText(draft.title);
            binding.retellingEditBodyInput.setText(draft.body);
            selectedChronicleId = draft.chronicleId;
            binding.retellingEditChronicleInput.setText(chronicleName(draft.chronicleId));
            setupAuthorDropdown(draft.authorEntityId);
        });

        viewModel.actionState().observe(this, resource -> {
            if (resource == null) {
                return;
            }
            ViewUtils.show(binding.retellingEditProgress, resource.isLoading());
            binding.retellingEditPublish.setEnabled(!resource.isLoading());
            binding.retellingEditSaveDraft.setEnabled(!resource.isLoading());
            if (resource.isError()) {
                ErrorMessages.show(binding.getRoot(), resource.error);
                viewModel.clearActionState();
            }
        });

        viewModel.finishRequested().observe(this, finished -> {
            if (!Boolean.TRUE.equals(finished)) {
                return;
            }
            boolean wasPublished = Boolean.TRUE.equals(viewModel.published().getValue());
            ViewUtils.toast(this, wasPublished
                    ? R.string.retelling_published_toast : R.string.retelling_draft_saved);
            finish();
        });
    }

    /** «От лица кого» — только герои партии (docs/api.md, раздел 7). */
    private void setupAuthorDropdown(@Nullable String authorEntityId) {
        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.retelling_author_none));
        for (EntityRoom hero : heroes) {
            if (!TextUtils.isEmpty(hero.name)) {
                labels.add(hero.name);
            }
        }
        ru.dndmemory.ui.common.Dropdowns.bind(binding.retellingEditAuthorInput, labels);
        String name = nameIndex.nameFor(authorEntityId);
        binding.retellingEditAuthorInput.setText(
                name == null ? getString(R.string.retelling_author_none) : name, false);
    }

    @Nullable
    private String selectedAuthorId() {
        CharSequence shown = binding.retellingEditAuthorInput.getText();
        if (shown == null) {
            return null;
        }
        String value = shown.toString().trim();
        if (value.isEmpty() || value.equals(getString(R.string.retelling_author_none))) {
            return null;
        }
        return nameIndex.idFor(value);
    }


    private String chronicleName(String id) {
        if (id == null) return "";
        for (ChronicleDto item : chronicles) if (id.equals(item.id)) return item.name == null ? "" : item.name;
        return "";
    }

    private void loadChronicles() {
        App.container(this).apiService().chronicles(campaignId).enqueue(new retrofit2.Callback<List<ChronicleDto>>() {
            @Override public void onResponse(@NonNull retrofit2.Call<List<ChronicleDto>> call, @NonNull retrofit2.Response<List<ChronicleDto>> response) {
                List<ChronicleDto> body = response.body();
                runOnUiThread(() -> {
                    chronicles.clear();
                    if (body != null) chronicles.addAll(body);
                    if (selectedChronicleId != null) binding.retellingEditChronicleInput.setText(chronicleName(selectedChronicleId));
                });
            }
            @Override public void onFailure(@NonNull retrofit2.Call<List<ChronicleDto>> call, @NonNull Throwable t) { }
        });
    }

    private void showChronicleSuggestions(String query) {
        LinearLayout box = binding.retellingEditChronicleSuggestions;
        box.removeAllViews();
        String needle = query == null ? "" : query.trim().toLowerCase(new Locale("ru"));
        if (needle.length() < 3) { box.setVisibility(View.GONE); return; }
        List<ChronicleDto> matches = new ArrayList<>();
        for (ChronicleDto item : chronicles) {
            if (item.name != null && item.name.toLowerCase(new Locale("ru")).contains(needle)) matches.add(item);
        }
        matches.sort((a, b) -> b.name.compareToIgnoreCase(a.name));
        int count = Math.min(5, matches.size());
        for (int i = 0; i < count; i++) {
            ChronicleDto item = matches.get(i);
            android.widget.Button row = new android.widget.Button(this);
            row.setAllCaps(false);
            row.setText(item.name + (item.date == null ? "" : "  ·  " + DateFormats.formatDate(item.date)));
            row.setBackgroundColor(Color.TRANSPARENT);
            row.setOnClickListener(v -> {
                selectedChronicleId = item.id;
                binding.retellingEditChronicleInput.setText(item.name);
                binding.retellingEditChronicleInput.setSelection(item.name.length());
                box.setVisibility(View.GONE);
            });
            box.addView(row);
        }
        if (matches.size() > 5) {
            TextView more = new TextView(this);
            more.setText("…");
            more.setPadding(24, 4, 24, 4);
            box.addView(more);
        }
        box.setVisibility(View.VISIBLE);
    }

    private void wrapSelection(String prefix, String suffix) {
        int start = Math.max(0, binding.retellingEditBodyInput.getSelectionStart());
        int end = Math.max(start, binding.retellingEditBodyInput.getSelectionEnd());
        String value = text(binding.retellingEditBodyInput.getText());
        String selected = value.substring(start, end);
        String replacement = prefix + selected + suffix;
        binding.retellingEditBodyInput.setText(value.substring(0, start) + replacement + value.substring(end));
        binding.retellingEditBodyInput.setSelection(start + prefix.length(), start + prefix.length() + selected.length());
    }

    private void togglePreview() {
        previewShown = !previewShown;
        View bodyContainer = (View) binding.retellingEditBodyInput.getParent();
        ViewUtils.show(bodyContainer, !previewShown);
        ViewUtils.show(binding.retellingEditPreview, previewShown);
        binding.retellingEditPreviewToggle.setText(previewShown
                ? R.string.action_edit_body : R.string.action_preview);
        if (previewShown) {
            String source = text(binding.retellingEditBodyInput.getText());
            if (source.matches("(?s).*<(p|div|h[1-6]|figure|img|blockquote|strong|em|ul|ol)\\b.*")) {
                binding.retellingEditPreview.setText(androidx.core.text.HtmlCompat.fromHtml(source, androidx.core.text.HtmlCompat.FROM_HTML_MODE_COMPACT));
            } else {
                binding.retellingEditPreview.setText(WikiMarkdown.render(this, source,
                        name -> nameIndex.idFor(name), (targetId, name, resolved) -> {
                            if (resolved && targetId != null) {
                                Nav.openEntity(this, campaignId, targetId);
                            }
                        }));
            }
            binding.retellingEditPreview.setMovementMethod(LinkMovementMethod.getInstance());
            binding.retellingEditPreview.setHighlightColor(Color.TRANSPARENT);
        }
    }

    private void collect() {
        viewModel.setTitle(text(binding.retellingEditTitleInput.getText()));
        viewModel.setBody(text(binding.retellingEditBodyInput.getText()));
        ChronicleDto selected = null;
        for (ChronicleDto item : chronicles) if (item.id != null && item.id.equals(selectedChronicleId)) selected = item;
        viewModel.setChronicleId(selectedChronicleId);
        viewModel.setSessionDate(selected == null ? null : selected.date);
        viewModel.setAuthorEntityId(selectedAuthorId());
    }

    private static String text(@Nullable CharSequence value) {
        return value == null ? "" : value.toString().trim();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @NonNull
    @Override
    protected String navActiveKey() {
        return "retellings";
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
