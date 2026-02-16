package com.example.papt.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.papt.data.EventRepository;
import com.example.papt.data.EventWithDetails;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// ViewModel (MVVM) экрана списка мероприятий: хранит данные, логику сортировки и фильтрации. Переживает смену конфигурации.
public class EventListViewModel extends AndroidViewModel {
    private final EventRepository repository;
    private final LiveData<List<EventWithDetails>> allEventsWithDetails;  // сырые данные из БД
    private final MutableLiveData<List<EventWithDetails>> filteredEvents = new MutableLiveData<>();  // то, что видит UI после сортировки/фильтра

    // константы для выбора типа сортировки и фильтра (используются в диалогах и коде)
    public static final int SORT_DATE = 0;
    public static final int SORT_ORGANIZER = 1;
    public static final int SORT_GUESTS_COUNT = 2;

    public static final int FILTER_ALL = 0;
    public static final int FILTER_FUTURE = 1;
    public static final int FILTER_PAST = 2;
    public static final int FILTER_BY_ORGANIZER = 3;
    public static final int FILTER_BY_GUEST = 4;

    private int currentSort = SORT_DATE;
    private int currentFilter = FILTER_ALL;
    private Long filterOrganizerId = null;
    private Long filterGuestId = null;
    private List<EventWithDetails> lastSourceList = null;  // кэш полного списка для повторного применения настроек

    private final MutableLiveData<Long> currentUserId = new MutableLiveData<>(null);  // для бейджа «Я организатор»/«Я приглашён»

    public EventListViewModel(@NonNull Application application) {
        super(application);
        repository = new EventRepository(application);
        allEventsWithDetails = repository.getAllEventsWithDetails();
    }

    public LiveData<List<EventWithDetails>> getFilteredEvents() {
        return filteredEvents;
    }

    public LiveData<List<EventWithDetails>> getAllEventsWithDetails() {
        return allEventsWithDetails;
    }

    public void setCurrentUserId(Long userId) {
        currentUserId.setValue(userId);
    }

    public LiveData<Long> getCurrentUserId() {
        return currentUserId;
    }

    // вызывается при получении данных из БД: фильтруем, сортируем, отдаём в UI через filteredEvents
    public void applySortAndFilter(List<EventWithDetails> list) {
        if (list == null) {
            filteredEvents.setValue(null);
            return;
        }
        lastSourceList = list;
        List<EventWithDetails> filtered = filter(list);
        sort(filtered);
        filteredEvents.setValue(filtered);
    }

    // после смены сортировки/фильтра в диалоге — пересчитываем список без нового запроса к БД
    public void reapplySortAndFilter() {
        if (lastSourceList != null) applySortAndFilter(lastSourceList);
    }

    private List<EventWithDetails> filter(List<EventWithDetails> list) {
        long now = System.currentTimeMillis();
        List<EventWithDetails> out = new ArrayList<>();
        for (EventWithDetails e : list) {
            if (e.getEvent() == null) continue;
            switch (currentFilter) {
                case FILTER_ALL:
                    out.add(e);
                    break;
                case FILTER_FUTURE:
                    if (e.getEvent().getDate() >= now) out.add(e);
                    break;
                case FILTER_PAST:
                    if (e.getEvent().getDate() < now) out.add(e);
                    break;
                case FILTER_BY_ORGANIZER:
                    if (filterOrganizerId != null && e.getEvent().getOrganizerId() != null
                        && e.getEvent().getOrganizerId().equals(filterOrganizerId))
                        out.add(e);
                    break;
                case FILTER_BY_GUEST:
                    if (filterGuestId != null && hasGuest(e, filterGuestId)) out.add(e);
                    break;
                default:
                    out.add(e);
            }
        }
        return out;
    }

    private boolean hasGuest(EventWithDetails e, long guestId) {
        if (e.getGuests() == null) return false;
        for (com.example.papt.data.Person g : e.getGuests()) {
            if (g.getId() == guestId) return true;
        }
        return false;
    }

    private void sort(List<EventWithDetails> list) {
        switch (currentSort) {
            case SORT_ORGANIZER:
                list.sort((a, b) -> {
                    String na = a.getOrganizer() != null ? a.getOrganizer().getName() : "";
                    String nb = b.getOrganizer() != null ? b.getOrganizer().getName() : "";
                    return na.toLowerCase(Locale.ROOT).compareTo(nb.toLowerCase(Locale.ROOT));
                });
                break;
            case SORT_GUESTS_COUNT:
                list.sort((a, b) -> Integer.compare(
                    a.getGuests() != null ? a.getGuests().size() : 0,
                    b.getGuests() != null ? b.getGuests().size() : 0
                ));
                break;
            case SORT_DATE:
            default:
                list.sort((a, b) -> Long.compare(a.getEvent().getDate(), b.getEvent().getDate()));
                break;
        }
    }

    public void setSort(int sort) {
        this.currentSort = sort;
    }

    public void setFilter(int filter, Long organizerId, Long guestId) {
        this.currentFilter = filter;
        this.filterOrganizerId = organizerId;
        this.filterGuestId = guestId;
    }

    public int getCurrentSort() {
        return currentSort;
    }

    public int getCurrentFilter() {
        return currentFilter;
    }

    public void deleteEvent(EventWithDetails ewd, EventRepository.EventRepositoryCallback<Void> callback) {
        if (ewd != null && ewd.getEvent() != null) {
            repository.deleteEvent(ewd.getEvent(), callback);
        }
    }

    public EventRepository getRepository() {
        return repository;
    }
}
