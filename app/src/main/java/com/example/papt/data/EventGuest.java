package com.example.papt.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// Связующая таблица многие-ко-многим: у одного события много гостей, один человек может быть гостем в разных событиях.
@Entity(
    tableName = "event_guests",
    primaryKeys = {"eventId", "personId"},  // составной первичный ключ
    foreignKeys = {
        @ForeignKey(entity = Event.class, parentColumns = "id", childColumns = "eventId", onDelete = ForeignKey.CASCADE),   // удаление события — удаляем связи
        @ForeignKey(entity = Person.class, parentColumns = "id", childColumns = "personId", onDelete = ForeignKey.CASCADE)
    },
    indices = {@Index("eventId"), @Index("personId")}
)
public class EventGuest {
    private long eventId;
    private long personId;

    public EventGuest(long eventId, long personId) {
        this.eventId = eventId;
        this.personId = personId;
    }

    public long getEventId() {
        return eventId;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
    }

    public long getPersonId() {
        return personId;
    }

    public void setPersonId(long personId) {
        this.personId = personId;
    }
}
