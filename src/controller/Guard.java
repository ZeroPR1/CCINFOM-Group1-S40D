package controller;

import java.util.function.Consumer;
import model.DaoException;

/** Runs a UI action and turns any failure into a message for the user instead of a crash. */
final class Guard {
  interface Action {
    void run() throws Exception;
  }

  private Guard() {}

  static void run(Consumer<String> showError, Action action) {
    try {
      action.run();
    } catch (IllegalArgumentException | DaoException e) {
      showError.accept(e.getMessage());
    } catch (Exception e) {
      e.printStackTrace();
      showError.accept("Unexpected error: " + e);
    }
  }
}
