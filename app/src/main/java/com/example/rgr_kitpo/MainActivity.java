package com.example.rgr_kitpo;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.rgr_kitpo.list.SinglyLinkedList;
import com.example.rgr_kitpo.persist.JsonSerializer;
import com.example.rgr_kitpo.persist.Serializer;
import com.example.rgr_kitpo.persist.TextSerializer;
import com.example.rgr_kitpo.type.Comparator;
import com.example.rgr_kitpo.type.UserFactory;
import com.example.rgr_kitpo.type.UserType;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Экран приложения — порт {@code HelloController} из ЛР1.
 * Логика операций повторяет ЛР1 (тела методов и тексты статусов — дословно),
 * платформенная обвязка — Android: {@code findViewById}, слушатели, строки из {@code strings.xml}.
 */
public class MainActivity extends AppCompatActivity {

    // Ключи сохранения состояния (Q8 = a: onSaveInstanceState)
    private static final String STATE_TYPE = "state_type";
    private static final String STATE_ELEMENTS = "state_elements";
    private static final String STATE_FORMAT = "state_format";

    private final UserFactory factory = new UserFactory();
    private SinglyLinkedList currentList = new SinglyLinkedList();
    private UserType currentPrototype;
    private boolean skipClearOnTypeChange = false;
    private Serializer serializer = new TextSerializer();
    private String fileExtension = ".txt";

    private MaterialAutoCompleteTextView ddType;
    private TextInputLayout tilValue;
    private TextInputEditText etValue;
    private TextInputEditText etIndex;
    private MaterialButton btnAddEnd;
    private MaterialButton btnFind;
    private MaterialButton btnInsert;
    private MaterialButton btnGet;
    private MaterialButton btnRemove;
    private MaterialButton btnSort;
    private MaterialButton btnFormat;
    private MaterialButton btnSave;
    private MaterialButton btnLoad;
    private MaterialButton btnClear;
    private ListView listItems;
    private TextView tvListTitle;
    private TextView tvEmpty;
    private TextView tvStatus;

    private RowAdapter adapter;

    // SAF (Q4 = a): выбор файла — Activity Result API (замена FileChooser из ЛР1)
    private final ActivityResultLauncher<String> createTxtLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/plain"), this::handleSave);
    private final ActivityResultLauncher<String> createJsonLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"), this::handleSave);
    private final ActivityResultLauncher<String[]> openDocumentLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::handleLoad);

    /** Строка списка: «[i]» (индекс по позиции в адаптере) + значение. */
    private static class RowAdapter extends ArrayAdapter<String> {

        RowAdapter(@NonNull android.content.Context context, @NonNull List<String> items) {
            super(context, R.layout.item_list_row, R.id.textValue, items);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View row = super.getView(position, convertView, parent);
            TextView index = row.findViewById(R.id.tvRowIndex);
            index.setText(getContext().getString(R.string.row_index, position));
            return row;
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        initTypeDropdown();

        adapter = new RowAdapter(this, new ArrayList<>());
        listItems.setAdapter(adapter);

        initListeners();

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        } else {
            updateListView();
        }
    }

    private void bindViews() {
        ddType = findViewById(R.id.ddType);
        tilValue = findViewById(R.id.tilValue);
        etValue = findViewById(R.id.etValue);
        etIndex = findViewById(R.id.etIndex);
        btnAddEnd = findViewById(R.id.btnAddEnd);
        btnFind = findViewById(R.id.btnFind);
        btnInsert = findViewById(R.id.btnInsert);
        btnGet = findViewById(R.id.btnGet);
        btnRemove = findViewById(R.id.btnRemove);
        btnSort = findViewById(R.id.btnSort);
        btnFormat = findViewById(R.id.btnFormat);
        btnSave = findViewById(R.id.btnSave);
        btnLoad = findViewById(R.id.btnLoad);
        btnClear = findViewById(R.id.btnClear);
        listItems = findViewById(R.id.listItems);
        tvListTitle = findViewById(R.id.tvListTitle);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvStatus = findViewById(R.id.tvStatus);
    }

    /**
     * Аналог {@code initialize()} из ЛР1: список типов из фабрики.
     * Как и в JavaFX, программный выбор первого типа (selectFirst) не вызывает
     * onTypeChanged: currentPrototype остаётся null до первого выбора пользователя
     * (checkPrototype() попросит «Сначала выберите тип данных»).
     * MaterialAutoCompleteTextView сообщает о выборе только по клику пользователя,
     * поэтому флаг «первого выбора» (нужный для Spinner) здесь не требуется.
     */
    private void initTypeDropdown() {
        List<String> typeNames = factory.getTypeNameList();
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, typeNames);
        ddType.setAdapter(typeAdapter);
        ddType.setOnItemClickListener((parent, view, position, id) -> onTypeChanged());

        // как typeSelector.getSelectionModel().selectFirst() в ЛР1
        ddType.setText(typeNames.get(0), false);
    }

    private void initListeners() {
        btnAddEnd.setOnClickListener(v -> onAddEnd());
        btnFind.setOnClickListener(v -> onFind());
        btnInsert.setOnClickListener(v -> onInsert());
        btnGet.setOnClickListener(v -> onGet());
        btnRemove.setOnClickListener(v -> onRemove());
        btnSort.setOnClickListener(v -> onSort());
        btnFormat.setOnClickListener(v -> onToggleFormat());
        btnSave.setOnClickListener(v -> onSave());
        btnLoad.setOnClickListener(v -> onLoad());
        btnClear.setOnClickListener(v -> onClear());
    }

    // ==================== Обработчики операций (порт HelloController) ====================

    private void onTypeChanged() {
        String name = selectedTypeName();
        if (name == null) return;
        currentPrototype = factory.getBuilderByName(name);
        if (currentPrototype == null) return;
        if (!skipClearOnTypeChange) {
            currentList.clear();
        }
        updateValuePrompt();
        updateListView();
        tvStatus.setText(getString(R.string.status_type, name, currentList.size()));
    }

    private void onAddEnd() {
        if (!checkPrototype()) return;
        try {
            Object item = currentPrototype.parseValue(etValue.getText().toString());
            currentList.addToEnd(item);
            updateListView();
            tvStatus.setText(getString(R.string.status_added, item));
            etValue.setText("");
        } catch (Exception e) {
            tvStatus.setText(getString(R.string.err_input, e.getMessage()));
        }
    }

    private void onInsert() {
        if (!checkPrototype()) return;
        try {
            int index = parseIndex();
            Object item = currentPrototype.parseValue(etValue.getText().toString());
            currentList.insert(index, item);
            updateListView();
            tvStatus.setText(getString(R.string.status_inserted, index, item));
            etValue.setText("");
        } catch (NumberFormatException e) {
            tvStatus.setText(R.string.err_index);
        } catch (Exception e) {
            tvStatus.setText(getString(R.string.err_common, e.getMessage()));
        }
    }

    private void onGet() {
        if (!checkPrototype()) return;
        try {
            int index = parseIndex();
            Object item = currentList.get(index);
            tvStatus.setText(getString(R.string.status_element, index, item));
            listItems.requestFocusFromTouch();
            listItems.setSelection(index);
        } catch (NumberFormatException e) {
            tvStatus.setText(R.string.err_index);
        } catch (Exception e) {
            tvStatus.setText(getString(R.string.err_common, e.getMessage()));
        }
    }

    private void onRemove() {
        if (!checkPrototype()) return;
        try {
            int index = parseIndex();
            Object removed = currentList.remove(index);
            updateListView();
            tvStatus.setText(getString(R.string.status_removed, index, removed));
        } catch (NumberFormatException e) {
            tvStatus.setText(R.string.err_index);
        } catch (Exception e) {
            tvStatus.setText(getString(R.string.err_common, e.getMessage()));
        }
    }

    private void onSort() {
        if (!checkPrototype()) return;
        try {
            Comparator comp = currentPrototype.getTypeComparator();
            currentList.sort(comp);
            updateListView();
            tvStatus.setText(R.string.status_sorted);
        } catch (Exception e) {
            tvStatus.setText(getString(R.string.err_sort, e.getMessage()));
        }
    }

    private void onFind() {
        if (!checkPrototype()) return;
        try {
            String search = etValue.getText().toString();
            Object found = currentList.firstThat(obj -> obj.toString().contains(search));
            if (found != null) {
                tvStatus.setText(getString(R.string.status_found, found));
                int idx = currentList.toArrayList().indexOf(found);
                if (idx >= 0) {
                    listItems.requestFocusFromTouch();
                    listItems.setSelection(idx);
                }
            } else {
                tvStatus.setText(getString(R.string.status_not_found, search));
            }
        } catch (Exception e) {
            tvStatus.setText(getString(R.string.err_find, e.getMessage()));
        }
    }

    private void onToggleFormat() {
        if (btnFormat.isChecked()) {
            serializer = new JsonSerializer();
            fileExtension = ".json";
            btnFormat.setText(R.string.btn_format_json);
            tvStatus.setText(R.string.status_format_json);
        } else {
            serializer = new TextSerializer();
            fileExtension = ".txt";
            btnFormat.setText(R.string.btn_format_txt);
            tvStatus.setText(R.string.status_format_txt);
        }
    }

    private void onSave() {
        if (!checkPrototype()) return;
        String suggestedName = "list_" + currentPrototype.typeName() + fileExtension;
        if (".json".equals(fileExtension)) {
            createJsonLauncher.launch(suggestedName);
        } else {
            createTxtLauncher.launch(suggestedName);
        }
    }

    private void onLoad() {
        if (!checkPrototype()) return;
        openDocumentLauncher.launch(new String[]{"text/plain", "application/json"});
    }

    // ==================== Файлы: SAF (Q4 = a) ====================

    private void handleSave(@Nullable Uri uri) {
        if (uri == null) return; // диалог отменён
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) {
                throw new IOException("не удалось открыть поток для записи");
            }
            serializer.save(currentPrototype, currentList, out);
            tvStatus.setText(getString(R.string.status_saved, displayName(uri)));
        } catch (Exception e) {
            tvStatus.setText(getString(R.string.err_save, e.getMessage()));
        }
    }

    private void handleLoad(@Nullable Uri uri) {
        if (uri == null) return; // диалог отменён
        try {
            String fileName = displayName(uri);

            // формат — по расширению файла (как в ЛР1: path.endsWith(".json"))
            Serializer loader;
            if (fileName.toLowerCase().endsWith(".json")) {
                loader = new JsonSerializer();
            } else {
                loader = new TextSerializer();
            }

            String fileTypeName;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    throw new IOException("не удалось открыть поток для чтения");
                }
                fileTypeName = loader.peekTypeName(in);
            }

            if (fileTypeName != null && (currentPrototype == null
                    || !fileTypeName.equals(currentPrototype.typeName()))) {
                skipClearOnTypeChange = true;
                ddType.setText(fileTypeName, false);
                onTypeChanged(); // как typeSelector.setValue(...) в ЛР1: тип переключается, список не чистится
                skipClearOnTypeChange = false;
            }

            SinglyLinkedList loaded;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    throw new IOException("не удалось открыть поток для чтения");
                }
                loaded = loader.load(factory, in);
            }
            currentList = loaded;

            if (loader instanceof JsonSerializer) {
                serializer = new JsonSerializer();
                fileExtension = ".json";
                btnFormat.setChecked(true);
                btnFormat.setText(R.string.btn_format_json);
            } else {
                serializer = new TextSerializer();
                fileExtension = ".txt";
                btnFormat.setChecked(false);
                btnFormat.setText(R.string.btn_format_txt);
            }
            updateListView();
            tvStatus.setText(getString(R.string.status_loaded, loaded.size(), fileName));
        } catch (Exception e) {
            tvStatus.setText(getString(R.string.err_load, e.getMessage()));
        }
    }

    /** Отображаемое имя файла из SAF-провайдера (как {@code file.getName()} в ЛР1). */
    @Nullable
    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    String name = cursor.getString(index);
                    if (name != null) return name;
                }
            }
        } catch (Exception ignored) {
            // провайдер не отдал имя — используем сегмент пути
        }
        String segment = uri.getLastPathSegment();
        return segment != null ? segment : uri.toString();
    }

    private void onClear() {
        currentList.clear();
        updateListView();
        tvStatus.setText(R.string.status_cleared);
    }


    // ==================== Служебные методы ====================

    private boolean checkPrototype() {
        if (currentPrototype == null) {
            tvStatus.setText(R.string.err_first_type);
            return false;
        }
        return true;
    }

    private int parseIndex() {
        return Integer.parseInt(etIndex.getText().toString().trim());
    }

    private String selectedTypeName() {
        CharSequence text = ddType.getText();
        return text == null ? null : text.toString().trim();
    }

    private void updateListView() {
        List<String> rows = new ArrayList<>();
        for (Object obj : currentList.toArrayList()) {
            rows.add(obj.toString());
        }
        adapter.clear();
        adapter.addAll(rows);
        adapter.notifyDataSetChanged();
        tvListTitle.setText(getString(R.string.list_title, currentList.size()));
        tvEmpty.setVisibility(currentList.size() == 0 ? View.VISIBLE : View.GONE);
    }

    private void updateValuePrompt() {
        if (currentPrototype == null) return;
        switch (currentPrototype.typeName()) {
            case "IntegerBitSet" -> tilValue.setHint(getString(R.string.hint_bitset));
            case "String" -> tilValue.setHint(getString(R.string.hint_string));
            default -> tilValue.setHint(getString(R.string.hint_value));
        }
    }

    // ==================== Сохранение состояния (Q8 = a) ====================

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_TYPE, currentPrototype == null ? null : currentPrototype.typeName());
        ArrayList<String> elements = new ArrayList<>();
        for (Object obj : currentList.toArrayList()) {
            elements.add(obj.toString());
        }
        outState.putStringArrayList(STATE_ELEMENTS, elements);
        outState.putString(STATE_FORMAT, fileExtension);
    }

    private void restoreState(@NonNull Bundle state) {
        String typeName = state.getString(STATE_TYPE);
        String extension = state.getString(STATE_FORMAT);
        ArrayList<String> elements = state.getStringArrayList(STATE_ELEMENTS);

        if (".json".equals(extension)) {
            serializer = new JsonSerializer();
            fileExtension = ".json";
            btnFormat.setChecked(true);
            btnFormat.setText(R.string.btn_format_json);
        } else {
            serializer = new TextSerializer();
            fileExtension = ".txt";
            btnFormat.setChecked(false);
            btnFormat.setText(R.string.btn_format_txt);
        }

        if (typeName != null) {
            UserType proto = factory.getBuilderByName(typeName);
            if (proto != null) {
                currentPrototype = proto;
                ddType.setText(typeName, false);
                updateValuePrompt();
            }
        }

        currentList = new SinglyLinkedList();
        if (currentPrototype != null && elements != null) {
            for (String s : elements) {
                currentList.addToEnd(currentPrototype.parseValue(s));
            }
        }
        updateListView();
        if (currentPrototype != null) {
            tvStatus.setText(getString(R.string.status_type, currentPrototype.typeName(), currentList.size()));
        }
    }
}

