package com.example.papt.data;

import java.util.ArrayList;
import java.util.List;

// Модель «мероприятие + организатор + гости» для экранов. Room хранит только Event и EventGuest, репозиторий собирает это в EventWithDetails.
public class EventWithDetails {
    private Event event;
    private Person organizer;
    private List<Person> guests;

    public EventWithDetails() {
        this.guests = new ArrayList<>();
    }

    public EventWithDetails(Event event, Person organizer, List<Person> guests) {
        this.event = event;
        this.organizer = organizer;
        this.guests = guests != null ? guests : new ArrayList<>();
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public Person getOrganizer() {
        return organizer;
    }

    public void setOrganizer(Person organizer) {
        this.organizer = organizer;
    }

    public List<Person> getGuests() {
        return guests;
    }

    public void setGuests(List<Person> guests) {
        this.guests = guests != null ? guests : new ArrayList<>();
    }
}
