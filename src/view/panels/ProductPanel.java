package view.panels;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import model.Const;
import model.Product;
import view.UiUtil;

/** Product record management: code, title, artist/director, format, category, genre, run time, stock, price. */
public class ProductPanel extends RecordPanel {
  private final JTextField code = new JTextField(12);
  private final JTextField title = new JTextField(20);
  private final JTextField artist = new JTextField(20);
  private final JComboBox<String> format = new JComboBox<>(Const.FORMATS);
  private final JComboBox<String> category = new JComboBox<>(Const.CATEGORIES);
  private final JTextField genre = new JTextField(14);
  private final JTextField runTime = new JTextField(6);
  private final JTextField stock = new JTextField(6);
  private final JTextField price = new JTextField(8);

  private final JComboBox<String> filterFormat = new JComboBox<>(UiUtil.withAll(Const.FORMATS));
  private final JComboBox<String> filterCategory = new JComboBox<>(UiUtil.withAll(Const.CATEGORIES));
  private final JComboBox<String> filterStock = new JComboBox<>(new String[]{"All", "In stock", "Out of stock"});

  public ProductPanel() {
    super("Product Records", "product code",
          new String[]{"Code", "Title", "Artist / Director", "Format", "Category", "Genre",
                       "Run Time (min)", "Stock", "Price", "Status"});

    category.setEnabled(false); // always follows the format: Vinyl/CD = Music, DVD/Blu-ray = Movie
    format.addActionListener(e -> category.setSelectedItem(Const.categoryFor((String) format.getSelectedItem())));

    addField("Product code", code);
    addField("Title", title);
    addField("Artist / Director", artist);
    addField("Format", format);
    addField("Media category (auto)", category);
    addField("Genre", genre);
    addField("Total run time (minutes)", runTime);
    addField("Stock", stock);
    addField("Price (PHP)", price);

    addFilter(new JLabel("Format:"));
    addFilter(filterFormat);
    addFilter(new JLabel("Category:"));
    addFilter(filterCategory);
    addFilter(new JLabel("Stock:"));
    addFilter(filterStock);
    clearForm();
  }

  /** Reads and validates the form; throws IllegalArgumentException with a user-friendly message. */
  public Product readForm() {
    String fmt = (String) format.getSelectedItem();

    return new Product(UiUtil.required(code.getText(), "Product code", 20).toUpperCase(),
                       UiUtil.required(title.getText(), "Title", 150),
                       UiUtil.required(artist.getText(), "Artist / Director", 120),
                       fmt, Const.categoryFor(fmt),
                       UiUtil.required(genre.getText(), "Genre", 50),
                       UiUtil.parseInt(runTime.getText(), "Total run time", 1, 100000),
                       UiUtil.parseInt(stock.getText(), "Stock", 0, 1000000),
                       UiUtil.parseDecimal(price.getText(), "Price", 0, 1000000));
  }

  public String getCodeText() { return code.getText().trim().toUpperCase(); }
  public String getFilterFormat() { return (String) filterFormat.getSelectedItem(); }
  public String getFilterCategory() { return (String) filterCategory.getSelectedItem(); }
  public String getFilterStock() { return (String) filterStock.getSelectedItem(); }

  public void showProducts(List<Product> products) {
    List<Object[]> rows = new ArrayList<>();

    for (Product p : products) {
      rows.add(new Object[]{p.code(), p.title(), p.artistDirector(), p.format(), p.category(),
                            p.genre(), p.runTime(), p.stock(), p.price().toPlainString(),
                            p.stock() == 0 ? "OUT OF STOCK" : "In stock"});
    }

    setRows(rows);
  }

  @Override
  protected void fillForm(int r) {
    code.setText(cell(r, 0));
    code.setEditable(false); // the code is the primary key, so it cannot change on update
    title.setText(cell(r, 1));
    artist.setText(cell(r, 2));
    format.setSelectedItem(cell(r, 3));
    genre.setText(cell(r, 5));
    runTime.setText(cell(r, 6));
    stock.setText(cell(r, 7));
    price.setText(cell(r, 8));
  }

  @Override
  public void clearForm() {
    code.setText("");
    code.setEditable(true);
    title.setText("");
    artist.setText("");
    format.setSelectedIndex(0);
    genre.setText("");
    runTime.setText("");
    stock.setText("0");
    price.setText("");
    table.clearSelection();
  }

  @Override
  public void resetFilters() {
    super.resetFilters();
    filterFormat.setSelectedIndex(0);
    filterCategory.setSelectedIndex(0);
    filterStock.setSelectedIndex(0);
  }
}
