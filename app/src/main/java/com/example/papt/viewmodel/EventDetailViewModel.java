package com.example.papt.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.papt.data.EventRepository;
import com.example.papt.data.EventWithDetails;

// ViewModel экрана детали мероприятия: даёт один EventWithDetails по id, делегирует удаление репозиторию.
public class EventDetailViewModel extends AndroidViewModel {
    private final EventRepository repository;

    public EventDetailViewModel(@NonNull Application application) {
        super(application);
        repository = new EventRepository(application);
    }

    public LiveData<EventWithDetails> getEventWithDetails(long eventId) {
        return repository.getEventWithDetails(eventId);
    }

    public void deleteEvent(com.example.papt.data.Event event, EventRepository.EventRepositoryCallback<Void> callback) {
        repository.deleteEvent(event, callback);
    }

    public EventRepository getRepository() {
        return repository;
    }
}
