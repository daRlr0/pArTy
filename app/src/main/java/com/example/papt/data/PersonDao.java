package com.example.papt.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

// DAO (Data Access Object): операции CRUD с таблицей persons. LiveData — для наблюдения из UI.
@Dao
public interface PersonDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Person person);  // возвращает id вставленной записи

    @Update
    void update(Person person);

    @Delete
    void delete(Person person);

    @Query("SELECT * FROM persons ORDER BY name ASC")
    LiveData<List<Person>> getAll();  // реактивный список для RecyclerView/Spinner

    @Query("SELECT * FROM persons WHERE id = :id")
    LiveData<Person> getById(long id);

    @Query("SELECT * FROM persons WHERE id = :id")
    Person getByIdSync(long id);  // синхронный запрос для вызова из фонового потока (репозиторий)
}
