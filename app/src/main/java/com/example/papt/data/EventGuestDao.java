package com.example.papt.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

// DAO для таблицы связей event_guests: добавление гостя к событию, получение списка id гостей.
@Dao
public interface EventGuestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(EventGuest eventGuest);

    @Delete
    void delete(EventGuest eventGuest);

    @Query("DELETE FROM event_guests WHERE eventId = :eventId AND personId = :personId")
    void deleteByEventAndPerson(long eventId, long personId);

    @Query("SELECT personId FROM event_guests WHERE eventId = :eventId")
    List<Long> getGuestIdsForEvent(long eventId);  // по этим id репозиторий подгружает Person

    @Query("DELETE FROM event_guests WHERE eventId = :eventId")
    void deleteAllForEvent(long eventId);  // при обновлении события перезаписываем список гостей
}
