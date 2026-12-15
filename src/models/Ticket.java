package models;

import java.time.LocalDateTime;

public class Ticket {

   private final String ticketNumber;
   private final Participant participant;
   private final Event event;
   private final LocalDateTime registeredAt;
   private TicketStatus status;
   private LocalDateTime attendedAt; 
    
   public Ticket(String ticketNumber, Participant participant, Event event) {
      this.ticketNumber = ticketNumber;
      this.participant = participant;
      this.event = event;
      this.registeredAt = LocalDateTime.now();
      this.status = TicketStatus.REGISTERED;
   }

   public String getTicketNumber() { 
      return ticketNumber; 
   }
    
   public Participant getParticipant()    { 
      return participant; 
   }
   
   public Event getEvent()                {
      return event; 
   }
   
   public LocalDateTime getRegisteredAt() { 
      return registeredAt; 
   }
   
   public TicketStatus getStatus()        { 
      return status; 
   }
   
   public LocalDateTime getAttendedAt()   { 
      return attendedAt; 
   }

   public boolean isActive() {
      return status != TicketStatus.CANCELLED;
   }

   public void cancel() {
      this.status = TicketStatus.CANCELLED;
   }

   public void markAttended() {
      this.status = TicketStatus.ATTENDED;
      this.attendedAt = LocalDateTime.now();
   }
}
