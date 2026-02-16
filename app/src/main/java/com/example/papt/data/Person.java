package com.example.papt.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

// Сущность Person: организатор или гость. Роль задаётся контекстом (в каком мероприятии участвует).
@Entity(tableName = "persons")
public class Person {
    @PrimaryKey(autoGenerate = true)  // Room сам генерирует id при вставке
    private long id;
    private String name;
    private String photoUrl;   // ссылка на фото для отображения (Glide)
    private String contacts;  // email или телефон для рассылки приглашений

    public Person() {
    }

    @Ignore  // этот конструктор не для Room: используем только при создании объекта в коде
    public Person(String name, String photoUrl, String contacts) {
        this.name = name;
        this.photoUrl = photoUrl;
        this.contacts = contacts;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getContacts() {
        return contacts;
    }

    public void setContacts(String contacts) {
        this.contacts = contacts;
    }

    @Override
    public String toString() {
        // для отображения в Spinner (выбор организатора) и в списках
        return name != null ? name : "";
    }
}
