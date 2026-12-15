package services;

import exceptions.DuplicateRecordException;
import exceptions.EventEaseException;
import exceptions.RecordNotFoundException;
import exceptions.ValidationException;
import models.Event;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;

public class EventManager {

   private final ArrayList<Event> events = new ArrayList<>();

   public Event addEvent(String eventId, String name, String category, LocalDate date, LocalTime time, String venue, int maxCapacity) throws EventEaseException {
      String id = Validator.requireId(eventId, "Event ID");
      String cleanName = Validator.requireText(name, "Event name");
      String cleanCategory = Validator.requireText(category, "Category");
      String cleanVenue = Validator.requireText(venue, "Venue");
      Validator.checkCapacity(maxCapacity);
      requireDate(date);
      requireTime(time);

      if (indexOf(id) != -1) {
         throw new DuplicateRecordException("Event ID \"" + id + "\" already exists.");
      }

      Event event = new Event(id, cleanName, cleanCategory, date, time, cleanVenue, maxCapacity);
      events.add(event);
      return event;
   }

   public Event findById(String eventId) throws RecordNotFoundException {
      int index = indexOf(eventId);

      if (index == -1) {
         throw new RecordNotFoundException("Event \"" + eventId + "\" was not found.");
      }

      return events.get(index);
   }

   public ArrayList<Event> getAllEvents() {
      return new ArrayList<>(events);
   }

   public ArrayList<Event> searchEvents(String keyword) {
      String key = keyword == null ? "" : keyword.trim().toLowerCase();
      ArrayList<Event> results = new ArrayList<>();

      for (Event e : events) {
         if (key.isEmpty() || e.getEventId().toLowerCase().contains(key) || e.getName().toLowerCase().contains(key)
             || e.getCategory().toLowerCase().contains(key) || e.getVenue().toLowerCase().contains(key)) {
            results.add(e);
         }
      }

      return results;
   }

   public ArrayList<Event> getUpcomingEvents() {
      LocalDate today = LocalDate.now();
      ArrayList<Event> upcoming = new ArrayList<>();

      for (Event e : events) {
         if (!e.getDate().isBefore(today)) {
            upcoming.add(e);
         }
      }

      upcoming.sort(Comparator.comparing(Event::getDate).thenComparing(Event::getTime));
      return upcoming;
   }

   public int getTotalEvents() {
      return events.size();
   }

   public void updateEvent(String eventId, String name, String category, LocalDate date, LocalTime time, String venue, int maxCapacity) throws EventEaseException {
      Event event = findById(eventId);
      String cleanName = Validator.requireText(name, "Event name");
      String cleanCategory = Validator.requireText(category, "Category");
      String cleanVenue = Validator.requireText(venue, "Venue");
      Validator.checkCapacity(maxCapacity);
      requireDate(date);
      requireTime(time);

      event.setName(cleanName);
      event.setCategory(cleanCategory);
      event.setDate(date);
      event.setTime(time);
      event.setVenue(cleanVenue);
      event.setMaxCapacity(maxCapacity);
   }

   public void removeEvent(String eventId) throws RecordNotFoundException {
      events.remove(findById(eventId));
   }

   private int indexOf(String eventId) {
      if (eventId == null) {
         return -1;
      }

      String id = eventId.trim();

      for (int i = 0; i < events.size(); i++) {
         if (events.get(i).getEventId().equalsIgnoreCase(id)) {
            return i;
         }
      }

      return -1;
   }

   private void requireDate(LocalDate date) throws ValidationException {
      if (date == null) {
         throw new ValidationException("Date is required.");
      }
   }

   private void requireTime(LocalTime time) throws ValidationException {
      if (time == null) {
         throw new ValidationException("Time is required.");
      }
   }
}
