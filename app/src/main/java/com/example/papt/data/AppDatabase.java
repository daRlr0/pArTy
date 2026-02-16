package com.example.papt.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// Единая точка доступа к локальной БД (паттерн Singleton). Источник данных — Room (Local Storage).
@Database(
    entities = {Person.class, Event.class, EventGuest.class},
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    // абстрактные методы: Room сам сгенерирует реализации DAO
    public abstract PersonDao personDao();
    public abstract EventDao eventDao();
    public abstract EventGuestDao eventGuestDao();

    // Singleton: одна БД на всё приложение; потокобезопасно (double-checked locking)
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "party_planner_db"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
