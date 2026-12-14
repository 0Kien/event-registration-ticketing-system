package models;

import java.time.LocalDate;
import java.time.LocalTime;

public class Event {

   public static final String[] CATEGORIES = {"Orientation", "Workshop", "Seminar", "Social", "Competition", "Other"};

   private final String eventId;
   private String name;
   private String category;
   private LocalDate date;
   private LocalTime time;
   private String venue;
   private int maxCapacity;
   
   public Event(String eventId, String name, String category, LocalDate date, LocalTime time, String venue, int maxCapacity) {
      this.eventId = eventId;
      this.name = name;
      this.category = category;
      this.date = date;
      this.time = time;
      this.venue = venue;
      this.maxCapacity = maxCapacity;
   }
   
   public String getEventId() { 
      return eventId; 
   }
   
   public String getName() { 
      return name; 
   }
   
   public String getCategory() { 
      return category; 
   }
   
   public LocalDate getDate() { 
      return date; 
   }
   
   public LocalTime getTime() { 
      return time; 
   }
   
   public String getVenue() { 
      return venue; 
   }
   
   public int getMaxCapacity() { 
      return maxCapacity;
   }
   
   public void setName(String name) { 
      this.name = name; 
   }
   
   public void setCategory(String category) { 
      this.category = category; 
   }
   
   public void setDate(LocalDate date) { 
      this.date = date; 
   }
   
   public void setTime(LocalTime time) { 
      this.time = time; 
   }
   
   public void setVenue(String venue) { 
      this.venue = venue; 
   }
   
   public void setMaxCapacity(int maxCapacity) { 
      this.maxCapacity = maxCapacity; 
   }
   
   @Override
   public String toString() {
      return eventId + " - " + name;
   }

}
