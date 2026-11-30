package controller;

import model.Product;
import model.ProductDAO;
import view.UiUtil;
import view.panels.ProductPanel;

public class ProductCtrl {
  private final ProductPanel view;
  private final ProductDAO dao;

  public ProductCtrl(ProductPanel view, ProductDAO dao) {
    this.view = view;
    this.dao = dao;

    view.getAddBtn().addActionListener(e -> guard(this::add));
    view.getUpdateBtn().addActionListener(e -> guard(this::update));
    view.getDeleteBtn().addActionListener(e -> guard(this::delete));
    view.getClearBtn().addActionListener(e -> view.clearForm());
    view.getViewByIdBtn().addActionListener(e -> guard(this::viewById));
    view.getShowAllBtn().addActionListener(e -> guard(this::refresh));
    view.getApplyFilterBtn().addActionListener(e -> guard(this::applyFilter));
    view.getResetFilterBtn().addActionListener(e -> guard(() -> { view.resetFilters(); refresh(); }));
  }

  private void guard(Guard.Action a) {
    Guard.run(view::showError, a);
  }

  public void refresh() throws Exception {
    view.showProducts(dao.findAll());
  }

  private void add() throws Exception {
    dao.add(view.readForm());
    view.clearForm();
    refresh();
    view.setStatus("Product added.");
  }

  private void update() throws Exception {
    Product p = view.readForm();

    if (!dao.update(p)) {
      throw new IllegalArgumentException("Product " + p.code() + " no longer exists.");
    }

    view.clearForm();
    refresh();
    view.setStatus("Product " + p.code() + " updated.");
  }

  private void delete() throws Exception {
    String code = UiUtil.required(view.getCodeText(), "Product code", 20);

    if (view.confirm("Delete product " + code + "?") && dao.delete(code)) {
      view.clearForm();
      refresh();
      view.setStatus("Product " + code + " deleted.");
    }
  }

  private void viewById() throws Exception {
    String code = UiUtil.required(view.getSearchText(), "Product code", 20).toUpperCase();
    Product p = dao.findById(code);
    view.showProducts(p == null ? java.util.List.of() : java.util.List.of(p));

    if (p == null) {
      view.setStatus("No product with code " + code + ".");
    } else {
      view.selectIfSingle();
    }
  }

  private void applyFilter() throws Exception {
    view.showProducts(dao.filter(view.getFilterFormat(), view.getFilterCategory(), view.getFilterStock()));
  }
}
