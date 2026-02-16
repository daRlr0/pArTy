package com.example.papt.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// Сущность Event — одно мероприятие. Связь с организатором через внешний ключ.
@Entity(
    tableName = "events",
    foreignKeys = @ForeignKey(
        entity = Person.class,
        parentColumns = "id",
        childColumns = "organizerId",
        onDelete = ForeignKey.SET_NULL   // при удалении организатора поле обнуляется, мероприятие остаётся
    ),
    indices = {@Index("organizerId")}     // индекс для быстрого поиска по организатору
)
public class Event {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String title;
    private String posterUrl;  // URL постера (загружается через Glide)
    private String address;
    private long date;         // дата и время в виде timestamp (мс)
    private Long organizerId;  // ссылка на Person; null — организатор не выбран

    public Event() {
    }

    @Ignore  // конструктор для создания события в коде, не для маппинга Room
    public Event(String title, String posterUrl, String address, long date, Long organizerId) {
        this.title = title;
        this.posterUrl = posterUrl;
        this.address = address;
        this.date = date;
        this.organizerId = organizerId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(Long organizerId) {
        this.organizerId = organizerId;
    }
}
