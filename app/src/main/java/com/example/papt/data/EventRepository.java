package com.example.papt.data;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Репозиторий (MVVM): единая точка доступа к данным. Собирает Event + организатор + гости в EventWithDetails.
public class EventRepository {
    private final EventDao eventDao;
    private final PersonDao personDao;
    private final EventGuestDao eventGuestDao;
    // запись в БД в фоне, чтобы не блокировать UI
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public EventRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        this.eventDao = db.eventDao();
        this.personDao = db.personDao();
        this.eventGuestDao = db.eventGuestDao();
    }

    // ——— События ———

    public LiveData<List<Event>> getAllEventsOrderByDate() {
        return eventDao.getAllEventsOrderByDate();
    }

    public LiveData<List<Event>> getAllEventsOrderByOrganizer() {
        return eventDao.getAllEventsOrderByTitle();
    }

    // вставка мероприятия и связей с гостями в одной транзакции (в фоне)
    public void insertEvent(Event event, List<Long> guestIds, EventRepositoryCallback<Long> callback) {
        executor.execute(() -> {
            long id = eventDao.insert(event);
            if (guestIds != null) {
                for (long pid : guestIds) {
                    eventGuestDao.insert(new EventGuest(id, pid));
                }
            }
            if (callback != null) callback.onResult(id);
        });
    }

    // обновление: сначала событие, потом перезапись списка гостей (удалить старые, вставить новые)
    public void updateEvent(Event event, List<Long> guestIds, EventRepositoryCallback<Void> callback) {
        executor.execute(() -> {
            eventDao.update(event);
            eventGuestDao.deleteAllForEvent(event.getId());
            if (guestIds != null) {
                for (long pid : guestIds) {
                    eventGuestDao.insert(new EventGuest(event.getId(), pid));
                }
            }
            if (callback != null) callback.onResult(null);
        });
    }

    public void deleteEvent(Event event, EventRepositoryCallback<Void> callback) {
        executor.execute(() -> {
            eventDao.delete(event);
            if (callback != null) callback.onResult(null);
        });
    }

    // загрузка одного мероприятия с организатором и списком гостей (MediatorLiveData объединяет источники)
    public LiveData<EventWithDetails> getEventWithDetails(long eventId) {
        MediatorLiveData<EventWithDetails> result = new MediatorLiveData<>();
        LiveData<Event> eventLive = eventDao.getEventById(eventId);
        result.addSource(eventLive, event -> {
            if (event == null) {
                result.setValue(null);
                return;
            }
            executor.execute(() -> {
                Person organizer = event.getOrganizerId() != null
                    ? personDao.getByIdSync(event.getOrganizerId()) : null;
                List<Long> gIds = eventGuestDao.getGuestIdsForEvent(event.getId());
                List<Person> guests = new ArrayList<>();
                for (Long pid : gIds) {
                    Person p = personDao.getByIdSync(pid);
                    if (p != null) guests.add(p);
                }
                EventWithDetails ewd = new EventWithDetails(event, organizer, guests);
                result.postValue(ewd);  // postValue — из фонового потока в Main
            });
        });
        return result;
    }

    // все мероприятия с деталями для экрана списка; сортировка/фильтр — в ViewModel
    public LiveData<List<EventWithDetails>> getAllEventsWithDetails() {
        MediatorLiveData<List<EventWithDetails>> result = new MediatorLiveData<>();
        LiveData<List<Event>> events = eventDao.getAllEventsOrderByDate();
        result.addSource(events, eventList -> {
            if (eventList == null) return;
            executor.execute(() -> {
                List<EventWithDetails> list = new ArrayList<>();
                for (Event e : eventList) {
                    Person org = e.getOrganizerId() != null ? personDao.getByIdSync(e.getOrganizerId()) : null;
                    List<Long> gIds = eventGuestDao.getGuestIdsForEvent(e.getId());
                    List<Person> guests = new ArrayList<>();
                    for (Long pid : gIds) {
                        Person p = personDao.getByIdSync(pid);
                        if (p != null) guests.add(p);
                    }
                    list.add(new EventWithDetails(e, org, guests));
                }
                result.postValue(list);
            });
        });
        return result;
    }

    // колбэк для асинхронных операций (insert/update/delete), результат возвращается в UI
    public interface EventRepositoryCallback<T> {
        void onResult(T value);
    }

    // ——— Люди (Person) ———

    public LiveData<List<Person>> getAllPersons() {
        return personDao.getAll();
    }

    public LiveData<Person> getPersonById(long id) {
        return personDao.getById(id);
    }

    public void insertPerson(Person person, EventRepositoryCallback<Long> callback) {
        executor.execute(() -> {
            long id = personDao.insert(person);
            if (callback != null) callback.onResult(id);
        });
    }

    public void updatePerson(Person person, EventRepositoryCallback<Void> callback) {
        executor.execute(() -> {
            personDao.update(person);
            if (callback != null) callback.onResult(null);
        });
    }

    public void deletePerson(Person person, EventRepositoryCallback<Void> callback) {
        executor.execute(() -> {
            personDao.delete(person);
            if (callback != null) callback.onResult(null);
        });
    }
}
