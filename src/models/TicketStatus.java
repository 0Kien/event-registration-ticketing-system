package models;

public enum TicketStatus { 
   REGISTERED("Registered"), ATTENDED("Attended"), CANCELLED("Cancelled");

   private final String label;

   TicketStatus(String label) {
      this.label = label;
   }

   @Override
   public String toString() {
      return label;
   }
}
