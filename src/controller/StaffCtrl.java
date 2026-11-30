package controller;

import java.util.List;
import model.Staff;
import model.StaffDAO;
import view.UiUtil;
import view.panels.StaffPanel;

public class StaffCtrl {
  private final StaffPanel view;
  private final StaffDAO dao;
  private final Staff loggedIn;

  public StaffCtrl(StaffPanel view, StaffDAO dao, Staff loggedIn) {
    this.view = view;
    this.dao = dao;
    this.loggedIn = loggedIn;

    view.getAddBtn().addActionListener(e -> guard(this::add));
    view.getUpdateBtn().addActionListener(e -> guard(this::update));
    view.getDeleteBtn().addActionListener(e -> guard(this::delete));
    view.getClearBtn().addActionListener(e -> view.clearForm());
    view.getViewByIdBtn().addActionListener(e -> guard(this::viewById));
    view.getShowAllBtn().addActionListener(e -> guard(this::refresh));
    view.getApplyFilterBtn().addActionListener(e -> guard(
        () -> view.showStaff(dao.filter(view.getFilterStatus(), view.getFilterRole()))));
    view.getResetFilterBtn().addActionListener(e -> guard(() -> { view.resetFilters(); refresh(); }));
  }

  private void guard(Guard.Action a) {
    Guard.run(view::showError, a);
  }

  public void refresh() throws Exception {
    view.showStaff(dao.findAll());
  }

  private void add() throws Exception {
    dao.add(view.readForm(false));
    view.clearForm();
    refresh();
    view.setStatus("Staff member added.");
  }

  private void update() throws Exception {
    Staff s = view.readForm(true);

    if (s.id() == loggedIn.id() && !s.isActive()) {
      throw new IllegalArgumentException("You cannot deactivate the account you are logged in with.");
    }

    if (!dao.update(s)) {
      throw new IllegalArgumentException("Staff member " + s.id() + " no longer exists.");
    }

    view.clearForm();
    refresh();
    view.setStatus("Staff member " + s.id() + " updated.");
  }

  private void delete() throws Exception {
    int id = UiUtil.parseId(view.getIdText(), "Staff ID");

    if (id == loggedIn.id()) {
      throw new IllegalArgumentException("You cannot delete the account you are logged in with.");
    }

    if (view.confirm("Delete staff member " + id + "? (Staff who have processed sales cannot be deleted; "
                     + "mark them Inactive instead.)") && dao.delete(id)) {
      view.clearForm();
      refresh();
      view.setStatus("Staff member " + id + " deleted.");
    }
  }

  private void viewById() throws Exception {
    int id = UiUtil.parseInt(view.getSearchText(), "Staff ID", 1, Integer.MAX_VALUE);
    Staff s = dao.findById(id);
    view.showStaff(s == null ? List.of() : List.of(s));

    if (s == null) {
      view.setStatus("No staff member with ID " + id + ".");
    } else {
      view.selectIfSingle();
    }
  }
}
