package model;

import java.time.LocalDate;

public record Staff(int id, String lastName, String firstName, String role,
                    LocalDate dateHired, String status) {
  public String fullName() {
    return lastName + ", " + firstName;
  }

  public boolean isActive() {
    return "Active".equals(status);
  }
}
