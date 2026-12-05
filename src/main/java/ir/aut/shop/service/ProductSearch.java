package ir.aut.shop.service;

import ir.aut.shop.model.ProductData;
import ir.aut.shop.model.ProductFilter;
import ir.aut.shop.model.ProductView;
import ir.aut.shop.model.Rules;
import ir.aut.shop.model.SortOrder;
import java.util.List;
import java.util.Locale;

/** Applies search rules to product snapshots independently of catalog storage. */
final class ProductSearch {
  private ProductSearch() {}

  static String normalizeQuery(String query) {
    String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    if (term.length() > Rules.MAX_SEARCH_LENGTH) {
      throw new IllegalArgumentException("Search maximum is 100");
    }
    return term;
  }

  /** Filters and sorts the supplied list of active product snapshots in place. */
  static void filterAndSort(
      List<ProductView> result, String term, ProductFilter filter, SortOrder sortOrder) {
    result.removeIf(
        value -> {
          String text =
              (value.data().name() + " " + value.data().description()).toLowerCase(Locale.ROOT);
          return !text.contains(term) || !matches(value, filter);
        });
    // Insertion sort keeps the selected ordering explicit and easy to follow.
    for (int i = 1; i < result.size(); i++) {
      ProductView current = result.get(i);
      int j = i - 1;
      while (j >= 0 && compareProducts(current, result.get(j), sortOrder) < 0) {
        result.set(j + 1, result.get(j));
        j--;
      }
      result.set(j + 1, current);
    }
  }

  private static int compareProducts(ProductView first, ProductView second, SortOrder sortOrder) {
    int result;
    switch (sortOrder) {
      case CHEAPEST:
        result = first.data().price().amount().compareTo(second.data().price().amount());
        break;
      case MOST_EXPENSIVE:
        result = second.data().price().amount().compareTo(first.data().price().amount());
        break;
      case NEWEST:
        result = second.createdAt().compareTo(first.createdAt());
        break;
      case MOST_POPULAR:
        result = Integer.compare(second.sold(), first.sold());
        break;
      case TOP_RATED:
        result = Double.compare(second.averageRating(), first.averageRating());
        break;
      default:
        throw new IllegalArgumentException("Unknown sort order");
    }
    if (result == 0) {
      return first.id().compareTo(second.id());
    }
    return result;
  }

  private static boolean matches(ProductView value, ProductFilter filter) {
    ProductData data = value.data();
    return (filter.categoryId() == null || data.categoryId().equals(filter.categoryId()))
        && (filter.minimumPrice() == null
            || data.price().amount().compareTo(filter.minimumPrice().amount()) >= 0)
        && (filter.maximumPrice() == null
            || data.price().amount().compareTo(filter.maximumPrice().amount()) <= 0)
        && (filter.brand() == null || data.brand().equalsIgnoreCase(filter.brand()))
        && (filter.minimumRating() == null || value.averageRating() >= filter.minimumRating())
        && (!filter.inStockOnly() || value.availableStock() > 0);
  }
}
