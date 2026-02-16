package com.example.papt;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.papt.data.Event;
import com.example.papt.data.EventWithDetails;
import com.example.papt.data.Person;
import com.google.android.material.textfield.TextInputEditText;
import com.example.papt.viewmodel.EventEditViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// Экран создания/редактирования мероприятия: поля названия, постера, места, даты, выбор организатора и гостей (через «Управление гостями»).
public class EventEditActivity extends AppCompatActivity {
    public static final String EXTRA_EVENT_ID = "event_id";
    public static final String EXTRA_GUEST_IDS = "guest_ids";

    private EventEditViewModel viewModel;
    private long eventId = 0;  // 0 = создание, иначе редактирование
    private long dateTimestamp = System.currentTimeMillis();
    private List<Long> selectedGuestIds = new ArrayList<>();  // id выбранных гостей (возвращаются из ManageGuestsActivity)
    private List<Person> allPersons = new ArrayList<>();
    private Long organizerIdToSelect = null;  // при открытии редактирования — какой организатор выбран (может прийти позже из LiveData)
    private ArrayAdapter<Person> organizerAdapter;

    // результат из «Управление гостями»: обновляем selectedGuestIds и при сохранении передаём в репозиторий
    private final ActivityResultLauncher<Intent> guestLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
            long[] ids = result.getData().getLongArrayExtra(ManageGuestsActivity.RESULT_GUEST_IDS);
            selectedGuestIds.clear();
            if (ids != null) for (long id : ids) selectedGuestIds.add(id);
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_edit);
        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, 0);
        setTitle(eventId == 0 ? R.string.create_event : R.string.edit_event);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        viewModel = new ViewModelProvider(this).get(EventEditViewModel.class);

        Spinner spinnerOrganizer = findViewById(R.id.spinnerOrganizer);
        organizerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, allPersons);
        organizerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOrganizer.setAdapter(organizerAdapter);

        viewModel.getAllPersons().observe(this, list -> {
            allPersons.clear();
            if (list != null) allPersons.addAll(list);
            organizerAdapter.notifyDataSetChanged();
            if (organizerIdToSelect != null) {
                Spinner sp = findViewById(R.id.spinnerOrganizer);
                for (int i = 0; i < allPersons.size(); i++) {
                    if (allPersons.get(i).getId() == organizerIdToSelect) {
                        sp.setSelection(i);
                        break;
                    }
                }
            }
        });

        if (eventId != 0) {
            viewModel.getEventWithDetails(eventId).observe(this, ewd -> {
                if (ewd == null || ewd.getEvent() == null) return;
                fillForm(ewd);
            });
        } else {
            updateDateButton();
        }

        findViewById(R.id.btnPickDate).setOnClickListener(v -> pickDateTime());
        findViewById(R.id.btnManageGuests).setOnClickListener(v -> {
            Intent i = new Intent(this, ManageGuestsActivity.class);
            i.putExtra(ManageGuestsActivity.EXTRA_EVENT_ID, eventId);
            long[] ids = new long[selectedGuestIds.size()];
            for (int j = 0; j < selectedGuestIds.size(); j++) ids[j] = selectedGuestIds.get(j);
            i.putExtra(ManageGuestsActivity.EXTRA_GUEST_IDS, ids);
            guestLauncher.launch(i);
        });
        findViewById(R.id.btnSaveEvent).setOnClickListener(v -> saveEvent(spinnerOrganizer));
    }

    private void fillForm(EventWithDetails ewd) {
        Event e = ewd.getEvent();
        ((TextInputEditText) findViewById(R.id.inputTitle)).setText(e.getTitle());
        ((TextInputEditText) findViewById(R.id.inputPosterUrl)).setText(e.getPosterUrl());
        ((TextInputEditText) findViewById(R.id.inputAddress)).setText(e.getAddress());
        dateTimestamp = e.getDate();
        updateDateButton();
        organizerIdToSelect = e.getOrganizerId();
        Spinner spinnerOrganizer = findViewById(R.id.spinnerOrganizer);
        if (e.getOrganizerId() != null && !allPersons.isEmpty()) {
            for (int i = 0; i < allPersons.size(); i++) {
                if (allPersons.get(i).getId() == e.getOrganizerId()) {
                    spinnerOrganizer.setSelection(i);
                    break;
                }
            }
        }
        selectedGuestIds = EventEditViewModel.guestIdsFromDetails(ewd);
        if (selectedGuestIds == null) selectedGuestIds = new ArrayList<>();
    }

    private void updateDateButton() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dateTimestamp);
        String s = String.format(Locale.getDefault(), "%02d.%02d.%d %02d:%02d",
            c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR),
            c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
        findViewById(R.id.btnPickDate).setContentDescription(s);
        ((com.google.android.material.button.MaterialButton) findViewById(R.id.btnPickDate)).setText(s);
    }

    private void pickDateTime() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dateTimestamp);
        new DatePickerDialog(this, (view, y, m, d) -> {
            c.set(y, m, d);
            new TimePickerDialog(this, (view2, h, min) -> {
                c.set(Calendar.HOUR_OF_DAY, h);
                c.set(Calendar.MINUTE, min);
                dateTimestamp = c.getTimeInMillis();
                updateDateButton();
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveEvent(Spinner spinnerOrganizer) {
        String title = ((TextInputEditText) findViewById(R.id.inputTitle)).getText() != null
            ? ((TextInputEditText) findViewById(R.id.inputTitle)).getText().toString().trim() : "";
        if (title.isEmpty()) {
            Toast.makeText(this, R.string.event_title, Toast.LENGTH_SHORT).show();
            return;
        }
        String posterUrl = ((TextInputEditText) findViewById(R.id.inputPosterUrl)).getText() != null
            ? ((TextInputEditText) findViewById(R.id.inputPosterUrl)).getText().toString().trim() : "";
        String address = ((TextInputEditText) findViewById(R.id.inputAddress)).getText() != null
            ? ((TextInputEditText) findViewById(R.id.inputAddress)).getText().toString().trim() : "";
        Long organizerId = null;
        if (spinnerOrganizer.getSelectedItem() instanceof Person) {
            organizerId = ((Person) spinnerOrganizer.getSelectedItem()).getId();
        }
        Event event = new Event(title, posterUrl, address, dateTimestamp, organizerId);
        if (eventId != 0) event.setId(eventId);
        viewModel.saveEvent(event, selectedGuestIds, id -> runOnUiThread(() -> {
            Toast.makeText(this, R.string.save, Toast.LENGTH_SHORT).show();
            if (eventId == 0) {
                Intent i = new Intent(this, EventDetailActivity.class);
                i.putExtra(EventDetailActivity.EXTRA_EVENT_ID, id);
                startActivity(i);
            }
            finish();
        }));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
