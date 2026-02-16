package com.example.papt;

import android.app.Application;

import com.example.papt.data.AppDatabase;
import com.example.papt.data.DatabaseSeeder;

// Класс Application: вызывается до любых Activity. Здесь инициализируем БД и при необходимости заполняем демо-данными.
public class PartyPlannerApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        DatabaseSeeder.seedIfEmpty(AppDatabase.getInstance(this));
    }
}
