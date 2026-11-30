package model;

import java.math.BigDecimal;

public record Product(String code, String title, String artistDirector, String format,
                      String category, String genre, int runTime, int stock, BigDecimal price) {
}
