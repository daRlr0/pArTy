package com.example.papt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.papt.adapter.ManageGuestsAdapter;
import com.example.papt.data.Person;
import com.example.papt.viewmodel.EventEditViewModel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Экран выбора гостей: показываем выбранных, можно добавить из списка людей или создать нового. Результат — массив id гостей (setResult).
public class ManageGuestsActivity extends AppCompatActivity {
    public static final String EXTRA_EVENT_ID = "event_id";
    public static final String EXTRA_GUEST_IDS = "guest_ids";  // вход: текущие id гостей
    public static final String RESULT_GUEST_IDS = "guest_ids";  // выход: итоговые id гостей

    private final Set<Long> selectedGuestIds = new HashSet<>();
    private ManageGuestsAdapter adapter;
    private EventEditViewModel viewModel;
    private List<Person> allPersons = new ArrayList<>();

    // если пользователь создал нового человека в PersonEditActivity — добавляем его в гости
    private final ActivityResultLauncher<Intent> addPersonLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
            long newId = result.getData().getLongExtra(PersonEditActivity.EXTRA_RESULT_PERSON_ID, 0);
            if (newId != 0) {
                selectedGuestIds.add(newId);
                refreshGuestList();
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_guests);
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        viewModel = new ViewModelProvider(this).get(EventEditViewModel.class);

        long[] ids = getIntent().getLongArrayExtra(EXTRA_GUEST_IDS);
        if (ids != null) for (long id : ids) selectedGuestIds.add(id);

        RecyclerView recycler = findViewById(R.id.recyclerGuests);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageGuestsAdapter(selectedGuestIds, this::refreshGuestList);
        recycler.setAdapter(adapter);

        viewModel.getAllPersons().observe(this, list -> {
            allPersons = list != null ? list : new ArrayList<>();
            refreshGuestList();
        });

        findViewById(R.id.btnAddGuest).setOnClickListener(v -> showAddGuestDialog());
        findViewById(R.id.btnDone).setOnClickListener(v -> applyResultAndFinish());
    }

    // передаём выбранные id гостей в EventEditActivity через setResult
    private void applyResultAndFinish() {
        long[] result = new long[selectedGuestIds.size()];
        int i = 0;
        for (Long id : selectedGuestIds) result[i++] = id;
        setResult(RESULT_OK, new Intent().putExtra(RESULT_GUEST_IDS, result));
        finish();
    }

    private void refreshGuestList() {
        List<Person> guests = new ArrayList<>();
        for (Person p : allPersons) {
            if (selectedGuestIds.contains(p.getId())) guests.add(p);
        }
        adapter.setItems(guests);
    }

    private void showAddGuestDialog() {
        if (allPersons.isEmpty()) {
            Toast.makeText(this, R.string.add_person, Toast.LENGTH_SHORT).show();
            addPersonLauncher.launch(new Intent(this, PersonEditActivity.class));
            return;
        }
        List<Person> notYet = new ArrayList<>();
        for (Person p : allPersons) {
            if (!selectedGuestIds.contains(p.getId())) notYet.add(p);
        }
        if (notYet.isEmpty()) {
            Toast.makeText(this, R.string.guests, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] names = new String[notYet.size()];
        for (int i = 0; i < notYet.size(); i++) names[i] = notYet.get(i).getName();
        new AlertDialog.Builder(this)
            .setTitle(R.string.select_guest)
            .setItems(names, (d, which) -> {
                selectedGuestIds.add(notYet.get(which).getId());
                refreshGuestList();
            })
            .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        long[] result = new long[selectedGuestIds.size()];
        int i = 0;
        for (Long id : selectedGuestIds) result[i++] = id;
        setResult(RESULT_OK, new Intent().putExtra(RESULT_GUEST_IDS, result));
    }

    @Override
    public boolean onSupportNavigateUp() {
        applyResultAndFinish();
        return true;
    }
}
