package services;

import exceptions.ValidationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class Validator {

   private Validator() { }
   
   public static String requireText(String value, String fieldName) throws ValidationException {
      if (value == null || value.trim().isEmpty()) {
         throw new ValidationException(fieldName + " is required.");
      }
      return value.trim();
   }

   public static String requireId(String value, String fieldName) throws ValidationException {
      String id = requireText(value, fieldName);
      if (id.length() > 20 || !id.matches("[A-Za-z0-9-]+")) { 
         throw new ValidationException(fieldName + " may only contain letters, numbers and dashes (max 20 characters).");
      }
      return id;
   }

   public static int parseCapacity(String value) throws ValidationException {
      String text = requireText(value, "Maximum capacity");
      try {
         int capacity = Integer.parseInt(text);
         checkCapacity(capacity);
         return capacity;
         
      } catch (NumberFormatException e) {
         throw new ValidationException("Maximum capacity must be a whole number.");
      }
   }

   public static void checkCapacity(int capacity) throws ValidationException {
      if (capacity < 1 || capacity > 1000) {
         throw new ValidationException("Maximum capacity must be between 1 and 1000.");
      }
   }

   public static LocalDate parseDate(String value) throws ValidationException {
      String text = requireText(value, "Date");
      try {
         return LocalDate.parse(text);
      } catch (DateTimeParseException e) {
         throw new ValidationException("Invalid date. Use the format yyyy-MM-dd (e.g. 2027-01-15).");
      }
   }

   public static LocalTime parseTime(String value) throws ValidationException {
      String text = requireText(value, "Time");
      try {
         return LocalTime.parse(text);
      } catch (DateTimeParseException e) {
         throw new ValidationException("Invalid time. Use 24-hour format HH:mm (e.g. 13:30).");
      }
   }

   public static void checkYearLevel(int yearLevel) throws ValidationException {
      if (yearLevel < 1 || yearLevel > 4) {
         throw new ValidationException("Year level must be between 1 and 4.");
      }
   }

   public static String requireEmail(String value) throws ValidationException {
      String email = requireText(value, "Email");
      if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
         throw new ValidationException("Email format is invalid (e.g. name@school.edu).");
      }
      return email;
   }
}
