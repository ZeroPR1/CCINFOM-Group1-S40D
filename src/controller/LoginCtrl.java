package controller;

import model.DaoException;
import model.Staff;
import model.StaffDAO;

public class LoginCtrl {
  private final StaffDAO dao = new StaffDAO();

  /** Logs in by staff ID. Only existing, Active staff may enter. */
  public Staff login(String idText) throws DaoException {
    int id;

    try {
      id = Integer.parseInt(idText == null ? "" : idText.trim());
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Enter your staff ID number.");
    }

    Staff s = dao.findById(id);

    if (s == null) {
      throw new IllegalArgumentException("No staff member with ID " + id + ".");
    }

    if (!s.isActive()) {
      throw new IllegalArgumentException("This staff account is inactive. Ask a manager for help.");
    }

    return s;
  }
}
