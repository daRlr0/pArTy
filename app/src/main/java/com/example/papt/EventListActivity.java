package com.example.papt;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.papt.adapter.EventListAdapter;
import com.example.papt.data.EventWithDetails;
import com.example.papt.viewmodel.EventListViewModel;

import java.util.List;

// Главный экран: список мероприятий в RecyclerView, кнопки «Сортировка» и «Фильтр», FAB — добавить событие.
public class EventListActivity extends AppCompatActivity {
    private EventListViewModel viewModel;
    private EventListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_list);
        setSupportActionBar(findViewById(R.id.toolbar));
        viewModel = new ViewModelProvider(this).get(EventListViewModel.class);  // получение ViewModel (MVVM)

        RecyclerView recycler = findViewById(R.id.recyclerEvents);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventListAdapter();
        adapter.setCurrentUserId(viewModel.getCurrentUserId().getValue());
        recycler.setAdapter(adapter);

        // подписка на LiveData: при изменении данных обновляем список (наблюдатель)
        viewModel.getCurrentUserId().observe(this, adapter::setCurrentUserId);
        viewModel.getAllEventsWithDetails().observe(this, list -> viewModel.applySortAndFilter(list));
        viewModel.getFilteredEvents().observe(this, this::submitList);

        adapter.setOnEventClickListener(ewd -> {
            Intent i = new Intent(this, EventDetailActivity.class);
            i.putExtra(EventDetailActivity.EXTRA_EVENT_ID, ewd.getEvent().getId());
            startActivity(i);
        });
        adapter.setOnEventDeleteListener(this::confirmDeleteEvent);

        findViewById(R.id.btnSort).setOnClickListener(v -> showSortDialog());
        findViewById(R.id.btnFilter).setOnClickListener(v -> showFilterDialog());
        findViewById(R.id.fabAdd).setOnClickListener(v -> {
            startActivity(new Intent(this, EventEditActivity.class));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_event_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_add_person) {
            startActivity(new Intent(this, PersonEditActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void submitList(List<EventWithDetails> list) {
        adapter.setItems(list);
    }

    // диалог выбора сортировки: по дате / по организатору / по количеству гостей
    private void showSortDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_sort, null);
        RadioGroup radio = view.findViewById(R.id.radioSort);
        int sort = viewModel.getCurrentSort();
        switch (sort) {
            case EventListViewModel.SORT_ORGANIZER:
                view.findViewById(R.id.sortOrganizer).setId(View.NO_ID);
                radio.check(R.id.sortOrganizer);
                break;
            case EventListViewModel.SORT_GUESTS_COUNT:
                view.findViewById(R.id.sortGuests).setId(View.NO_ID);
                radio.check(R.id.sortGuests);
                break;
            default:
                radio.check(R.id.sortDate);
                break;
        }
        radio.check(sort == EventListViewModel.SORT_ORGANIZER ? R.id.sortOrganizer
            : sort == EventListViewModel.SORT_GUESTS_COUNT ? R.id.sortGuests : R.id.sortDate);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        view.findViewById(R.id.btnSortApply).setOnClickListener(v2 -> {
            int id = radio.getCheckedRadioButtonId();
            if (id == R.id.sortOrganizer) viewModel.setSort(EventListViewModel.SORT_ORGANIZER);
            else if (id == R.id.sortGuests) viewModel.setSort(EventListViewModel.SORT_GUESTS_COUNT);
            else viewModel.setSort(EventListViewModel.SORT_DATE);
            viewModel.reapplySortAndFilter();
            dialog.dismiss();
        });
        dialog.show();
    }

    // диалог фильтра: все / будущие / прошедшие / по организатору / по гостю
    private void showFilterDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_filter, null);
        RadioGroup radio = view.findViewById(R.id.radioFilter);
        int filter = viewModel.getCurrentFilter();
        radio.check(filter == EventListViewModel.FILTER_FUTURE ? R.id.filterFuture
            : filter == EventListViewModel.FILTER_PAST ? R.id.filterPast
            : filter == EventListViewModel.FILTER_BY_ORGANIZER ? R.id.filterByOrganizer
            : filter == EventListViewModel.FILTER_BY_GUEST ? R.id.filterByGuest
            : R.id.filterAll);
        AlertDialog filterDialog = new AlertDialog.Builder(this).setView(view).create();
        view.findViewById(R.id.btnFilterApply).setOnClickListener(v2 -> {
            int id = radio.getCheckedRadioButtonId();
            int f = EventListViewModel.FILTER_ALL;
            if (id == R.id.filterFuture) f = EventListViewModel.FILTER_FUTURE;
            else if (id == R.id.filterPast) f = EventListViewModel.FILTER_PAST;
            else if (id == R.id.filterByOrganizer) f = EventListViewModel.FILTER_BY_ORGANIZER;
            else if (id == R.id.filterByGuest) f = EventListViewModel.FILTER_BY_GUEST;
            viewModel.setFilter(f, null, null);
            viewModel.reapplySortAndFilter();
            filterDialog.dismiss();
        });
        filterDialog.show();
    }

    // подтверждение удаления мероприятия перед вызовом viewModel.deleteEvent
    private void confirmDeleteEvent(EventWithDetails ewd) {
        new AlertDialog.Builder(this)
            .setMessage(R.string.confirm_delete_event)
            .setPositiveButton(R.string.yes, (d, w) -> viewModel.deleteEvent(ewd, aVoid -> runOnUiThread(() -> {
                Toast.makeText(this, R.string.delete, Toast.LENGTH_SHORT).show();
            })))
            .setNegativeButton(R.string.no, null)
            .show();
    }
}
