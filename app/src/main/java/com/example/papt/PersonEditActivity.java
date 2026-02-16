package com.example.papt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.papt.data.Person;
import com.example.papt.viewmodel.PersonEditViewModel;
import com.google.android.material.textfield.TextInputEditText;

// Экран создания/редактирования Person (имя, контакты, фото URL). При сохранении можно вернуть id в setResult для вызывающего.
public class PersonEditActivity extends AppCompatActivity {
    public static final String EXTRA_PERSON_ID = "person_id";  // если передан — режим редактирования
    public static final String EXTRA_RESULT_PERSON_ID = "result_person_id";  // в результате — id сохранённого человека

    private PersonEditViewModel viewModel;
    private long personId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_person_edit);
        personId = getIntent().getLongExtra(EXTRA_PERSON_ID, 0);
        setTitle(personId == 0 ? R.string.add_person : R.string.person_name);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        viewModel = new ViewModelProvider(this).get(PersonEditViewModel.class);

        if (personId != 0) {
            viewModel.getPerson(personId).observe(this, p -> {
                if (p != null) {
                    ((TextInputEditText) findViewById(R.id.inputPersonName)).setText(p.getName());
                    ((TextInputEditText) findViewById(R.id.inputPersonContacts)).setText(p.getContacts());
                    ((TextInputEditText) findViewById(R.id.inputPersonPhotoUrl)).setText(p.getPhotoUrl());
                }
            });
        }

        findViewById(R.id.btnSavePerson).setOnClickListener(v -> save());
    }

    private void save() {
        // валидация: имя обязательно
        String name = ((TextInputEditText) findViewById(R.id.inputPersonName)).getText() != null
            ? ((TextInputEditText) findViewById(R.id.inputPersonName)).getText().toString().trim() : "";
        if (name.isEmpty()) {
            Toast.makeText(this, R.string.person_name, Toast.LENGTH_SHORT).show();
            return;
        }
        String contacts = ((TextInputEditText) findViewById(R.id.inputPersonContacts)).getText() != null
            ? ((TextInputEditText) findViewById(R.id.inputPersonContacts)).getText().toString().trim() : "";
        String photoUrl = ((TextInputEditText) findViewById(R.id.inputPersonPhotoUrl)).getText() != null
            ? ((TextInputEditText) findViewById(R.id.inputPersonPhotoUrl)).getText().toString().trim() : "";
        Person p = new Person(name, photoUrl, contacts);
        if (personId != 0) p.setId(personId);
        viewModel.savePerson(p, id -> runOnUiThread(() -> {
            Toast.makeText(this, R.string.save, Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK, new Intent().putExtra(EXTRA_RESULT_PERSON_ID, id));
            finish();
        }));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
