package com.example.papt;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.papt.adapter.GuestListAdapter;
import com.example.papt.data.EventWithDetails;
import com.example.papt.viewmodel.EventDetailViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Экран детали мероприятия: постер, название, дата, место, организатор, гости. Редактировать / удалить / пригласить по email.
public class EventDetailActivity extends AppCompatActivity {
    public static final String EXTRA_EVENT_ID = "event_id";

    private EventDetailViewModel viewModel;
    private long eventId;
    private GuestListAdapter guestAdapter;
    private EventWithDetails lastEwd;  // кэш для удаления по меню (нужен объект Event)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);
        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, 0);
        if (eventId == 0) {
            finish();
            return;
        }
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        viewModel = new ViewModelProvider(this).get(EventDetailViewModel.class);

        guestAdapter = new GuestListAdapter();
        ((RecyclerView) findViewById(R.id.recyclerGuests)).setLayoutManager(new LinearLayoutManager(this));
        ((RecyclerView) findViewById(R.id.recyclerGuests)).setAdapter(guestAdapter);

        viewModel.getEventWithDetails(eventId).observe(this, this::bind);  // при получении данных заполняем экран

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent i = new Intent(this, EventEditActivity.class);
            i.putExtra(EventEditActivity.EXTRA_EVENT_ID, eventId);
            startActivity(i);
        });
        findViewById(R.id.btnInvite).setOnClickListener(v -> sendInviteEmail());
    }

    private void bind(EventWithDetails ewd) {
        if (ewd == null || ewd.getEvent() == null) return;
        lastEwd = ewd;
        setTitle(ewd.getEvent().getTitle());
        findViewById(R.id.detailTitle).setVisibility(android.view.View.VISIBLE);
        ((android.widget.TextView) findViewById(R.id.detailTitle)).setText(ewd.getEvent().getTitle());
        ((android.widget.TextView) findViewById(R.id.detailDate)).setText(
            new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date(ewd.getEvent().getDate())));
        ((android.widget.TextView) findViewById(R.id.detailAddress)).setText(ewd.getEvent().getAddress());
        if (ewd.getEvent().getPosterUrl() != null && !ewd.getEvent().getPosterUrl().isEmpty()) {
            Glide.with(this).load(ewd.getEvent().getPosterUrl()).centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade()).into((android.widget.ImageView) findViewById(R.id.detailPoster));
        }
        if (ewd.getOrganizer() != null) {
            findViewById(R.id.organizerRow).setVisibility(android.view.View.VISIBLE);
            ((android.widget.TextView) findViewById(R.id.organizerName)).setText(ewd.getOrganizer().getName());
            if (ewd.getOrganizer().getPhotoUrl() != null && !ewd.getOrganizer().getPhotoUrl().isEmpty()) {
                Glide.with(this).load(ewd.getOrganizer().getPhotoUrl()).circleCrop()
                    .transition(DrawableTransitionOptions.withCrossFade()).into((android.widget.ImageView) findViewById(R.id.organizerPhoto));
            }
        } else {
            findViewById(R.id.organizerRow).setVisibility(android.view.View.GONE);
        }
        guestAdapter.setItems(ewd.getGuests());
    }

    private void sendInviteEmail() {
        viewModel.getEventWithDetails(eventId).observe(this, ewd -> {
            if (ewd == null || ewd.getEvent() == null) return;
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("message/rfc822");
            i.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name) + ": " + ewd.getEvent().getTitle());
            StringBuilder body = new StringBuilder();
            body.append(getString(R.string.invite)).append(": ").append(ewd.getEvent().getTitle()).append("\n");
            body.append(getString(R.string.event_date)).append(": ");
            body.append(new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date(ewd.getEvent().getDate()))).append("\n");
            body.append(getString(R.string.event_address)).append(": ").append(ewd.getEvent().getAddress());
            i.putExtra(Intent.EXTRA_TEXT, body.toString());
            try {
                startActivity(Intent.createChooser(i, getString(R.string.send_invite_email)));
            } catch (Exception e) {
                Toast.makeText(this, R.string.send_invite_email, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        if (item.getItemId() == R.id.action_delete && lastEwd != null && lastEwd.getEvent() != null) {
            new AlertDialog.Builder(this)
                .setMessage(R.string.confirm_delete_event)
                .setPositiveButton(R.string.yes, (d, w) -> viewModel.deleteEvent(lastEwd.getEvent(), aVoid -> runOnUiThread(() -> {
                    Toast.makeText(this, R.string.delete, Toast.LENGTH_SHORT).show();
                    finish();
                })))
                .setNegativeButton(R.string.no, null)
                .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_event_detail, menu);
        return true;
    }
}
