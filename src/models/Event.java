package models;

import java.time.LocalDate;
import java.time.LocalTime;

public class Event {

   static final String[] CATEGORIES = {"Orientation", "Workshop", "Seminar", "Social", "Competition", "Other"};

   final String eventId;
   String name;
   String category;
   LocalDate date;
   LocalTime time;
   String venue;
   int maxCapacity;
   
   Event(String eventId, String name, String category, LocalDate date, LocalTime time, String venue, int maxCapacity) {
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

}
