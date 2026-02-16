package com.example.papt.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.papt.data.Event;
import com.example.papt.data.EventRepository;
import com.example.papt.data.EventWithDetails;
import com.example.papt.data.Person;

import java.util.List;
import java.util.stream.Collectors;

// ViewModel экрана создания/редактирования мероприятия: загрузка события и списка людей, сохранение (insert или update).
public class EventEditViewModel extends AndroidViewModel {
    private final EventRepository repository;

    public EventEditViewModel(@NonNull Application application) {
        super(application);
        repository = new EventRepository(application);
    }

    public LiveData<EventWithDetails> getEventWithDetails(long eventId) {
        return repository.getEventWithDetails(eventId);
    }

    public LiveData<List<Person>> getAllPersons() {
        return repository.getAllPersons();  // для Spinner организатора и выбора гостей
    }

    // id == 0 — создание, иначе обновление; callback вызывается по завершении (на главном потоке вызывающий сам переключит)
    public void saveEvent(Event event, List<Long> guestIds, EventRepository.EventRepositoryCallback<Long> callback) {
        if (event.getId() == 0) {
            repository.insertEvent(event, guestIds, callback);
        } else {
            repository.updateEvent(event, guestIds, (EventRepository.EventRepositoryCallback<Void>) v -> {
                if (callback != null) callback.onResult(event.getId());
            });
        }
    }

    // из EventWithDetails в список id гостей для передачи в insertEvent/updateEvent
    public static List<Long> guestIdsFromDetails(EventWithDetails ewd) {
        if (ewd == null || ewd.getGuests() == null) return null;
        return ewd.getGuests().stream().map(Person::getId).collect(Collectors.toList());
    }
}
