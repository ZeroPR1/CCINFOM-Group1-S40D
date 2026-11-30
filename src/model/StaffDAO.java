package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Database logic for staff records. */
public class StaffDAO extends BaseDAO {
  private static final String SELECT =
      "SELECT staff_id, last_name, first_name, `role`, date_hired, activity_status FROM staff ";

  private static final RowMapper<Staff> MAPPER = rs -> new Staff(
      rs.getInt("staff_id"), rs.getString("last_name"), rs.getString("first_name"),
      rs.getString("role"), rs.getObject("date_hired", LocalDate.class),
      rs.getString("activity_status"));

  public void add(Staff s) throws DaoException {
    execute("INSERT INTO staff (last_name, first_name, `role`, date_hired, activity_status) " +
            "VALUES (?,?,?,?,?)",
            s.lastName(), s.firstName(), s.role(), s.dateHired(), s.status());
  }

  public boolean update(Staff s) throws DaoException {
    return execute("UPDATE staff SET last_name=?, first_name=?, `role`=?, date_hired=?, " +
                   "activity_status=? WHERE staff_id=?",
                   s.lastName(), s.firstName(), s.role(), s.dateHired(), s.status(), s.id()) > 0;
  }

  public boolean delete(int id) throws DaoException {
    return execute("DELETE FROM staff WHERE staff_id=?", id) > 0;
  }

  public Staff findById(int id) throws DaoException {
    List<Staff> found = query(SELECT + "WHERE staff_id=?", MAPPER, id);

    return found.isEmpty() ? null : found.get(0);
  }

  public List<Staff> findAll() throws DaoException {
    return query(SELECT + "ORDER BY last_name, first_name", MAPPER);
  }

  /** Staff filtered by activity status and role; null or "All" ignores that filter. */
  public List<Staff> filter(String status, String role) throws DaoException {
    StringBuilder sql = new StringBuilder(SELECT + "WHERE 1=1");
    List<Object> params = new ArrayList<>();

    if (isSet(status)) {
      sql.append(" AND activity_status = ?");
      params.add(status);
    }

    if (isSet(role)) {
      sql.append(" AND `role` = ?");
      params.add(role);
    }

    sql.append(" ORDER BY last_name, first_name");
    return query(sql.toString(), MAPPER, params.toArray());
  }
}
