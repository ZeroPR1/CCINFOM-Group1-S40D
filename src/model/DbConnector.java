package model;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to the database. A fresh connection is handed out for every
 * operation, so transactions in one DAO call can never interfere with another.
 * Credentials come from db.properties (working directory first, then classpath).
 */
public final class DbConnector {
  private static Properties props;

  private DbConnector() {}

  public static synchronized Connection getConnection() throws SQLException {
    if (props == null) {
      props = load();
    }

    return DriverManager.getConnection(props.getProperty("db.url"),
                                       props.getProperty("db.user"),
                                       props.getProperty("db.password", ""));
  }

  private static Properties load() throws SQLException {
    File file = new File("db.properties");
    Properties p = new Properties();

    try (InputStream in = file.exists() ? new FileInputStream(file)
                                        : DbConnector.class.getResourceAsStream("/db.properties")) {
      if (in == null) {
        throw new SQLException("db.properties was not found. Put it next to the run script.", "08001");
      }

      p.load(in);
    } catch (IOException e) {
      throw new SQLException("Could not read db.properties: " + e.getMessage(), "08001", e);
    }

    return p;
  }
}
