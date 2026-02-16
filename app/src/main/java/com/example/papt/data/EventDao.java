package com.example.papt.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

// DAO для мероприятий: CRUD и запросы для списка/детали. EventWithDetails собирается в репозитории.
@Dao
public interface EventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Event event);

    @Update
    void update(Event event);

    @Delete
    void delete(Event event);

    @Query("SELECT * FROM events ORDER BY date ASC")
    LiveData<List<Event>> getAllEvents();

    @Query("SELECT * FROM events WHERE id = :eventId")
    LiveData<Event> getEventById(long eventId);

    @Query("SELECT * FROM events WHERE id = :eventId")
    Event getEventByIdSync(long eventId);  // для репозитория (фоновый поток)

    @Query("SELECT * FROM events ORDER BY date ASC")
    LiveData<List<Event>> getAllEventsOrderByDate();

    @Query("SELECT * FROM events ORDER BY title ASC")
    LiveData<List<Event>> getAllEventsOrderByTitle();

    @Query("SELECT COUNT(*) FROM events")
    int getEventCount();  // для проверки «БД пуста» при первичной загрузке
}
