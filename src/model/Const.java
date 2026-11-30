package model;

/** Fixed lists of allowed values shared by the database and the UI. */
public final class Const {
  public static final String[] FORMATS = {"Vinyl", "CD", "DVD", "Blu-ray"};
  public static final String[] CATEGORIES = {"Music", "Movie"};
  public static final String[] ROLES = {"Manager", "Cashier", "Stock Clerk"};
  public static final String[] STATUSES = {"Active", "Inactive"};

  private Const() {}

  /** Vinyl and CD are Music; DVD and Blu-ray are Movie. */
  public static String categoryFor(String format) {
    return ("Vinyl".equals(format) || "CD".equals(format)) ? "Music" : "Movie";
  }
}
