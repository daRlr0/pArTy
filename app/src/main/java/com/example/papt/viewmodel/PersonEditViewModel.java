package com.example.papt.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.papt.data.EventRepository;
import com.example.papt.data.Person;

// ViewModel экрана создания/редактирования Person: загрузка по id, сохранение (insert/update), удаление.
public class PersonEditViewModel extends AndroidViewModel {
    private final EventRepository repository;

    public PersonEditViewModel(@NonNull Application application) {
        super(application);
        repository = new EventRepository(application);
    }

    public LiveData<Person> getPerson(long id) {
        return repository.getPersonById(id);
    }

    public void savePerson(Person person, EventRepository.EventRepositoryCallback<Long> callback) {
        if (person.getId() == 0) {
            repository.insertPerson(person, callback);
        } else {
            repository.updatePerson(person, (EventRepository.EventRepositoryCallback<Void>) v -> {
                if (callback != null) callback.onResult(person.getId());
            });
        }
    }

    public void deletePerson(Person person, EventRepository.EventRepositoryCallback<Void> callback) {
        repository.deletePerson(person, callback);
    }

    public EventRepository getRepository() {
        return repository;
    }
}
