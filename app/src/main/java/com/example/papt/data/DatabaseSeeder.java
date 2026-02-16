package com.example.papt.data;

import java.util.concurrent.Executors;

// Первичная загрузка демо-данных при первом запуске (если в БД ещё нет мероприятий).
public final class DatabaseSeeder {

    public static void seedIfEmpty(AppDatabase db) {
        Executors.newSingleThreadExecutor().execute(() -> {
            if (db.eventDao().getEventCount() > 0) return;  // уже есть данные — не заполняем
            // создаём двух людей и одно мероприятие с организатором и одним гостем
            Person p1 = new Person("Анна", "", "anna@example.com");
            Person p2 = new Person("Борис", "", "boris@example.com");
            long id1 = db.personDao().insert(p1);
            long id2 = db.personDao().insert(p2);
            Event e = new Event("День рождения", "", "Парк Победы", System.currentTimeMillis() + 86400000 * 7, id1);
            long eventId = db.eventDao().insert(e);
            db.eventGuestDao().insert(new EventGuest(eventId, id2));
        });
    }
}
