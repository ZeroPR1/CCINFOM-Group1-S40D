package model;

import java.time.LocalDate;

public record Customer(int number, String lastName, String firstName, String email,
                       LocalDate registrationDate) {
  public String fullName() {
    return lastName + ", " + firstName;
  }
}
