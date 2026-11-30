package ir.aut.shop.service;

import ir.aut.shop.model.Category;
import ir.aut.shop.model.Product;
import ir.aut.shop.model.ProductData;
import ir.aut.shop.model.ProductFilter;
import ir.aut.shop.model.ProductView;
import ir.aut.shop.model.Review;
import ir.aut.shop.model.ReviewView;
import ir.aut.shop.model.Rules;
import ir.aut.shop.model.SortOrder;
import ir.aut.shop.model.StockChange;
import ir.aut.shop.model.StockView;
import ir.aut.shop.model.User;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Coordinates product service operations. */
public final class ProductService {
  private int nextId = 1;
  private final AuthService auth;
  private final Map<String, Category> categories = new LinkedHashMap<>();
  private final Map<String, Product> products = new LinkedHashMap<>();
  private final Map<String, Review> reviews = new LinkedHashMap<>();
  private final List<StockChange> stockChanges = new ArrayList<>();

  public ProductService(AuthService auth) {
    this.auth = auth;
  }

  /** Creates a named active category; requires administrator access. */
  public String createCategory(String sessionId, String name) {
    auth.requireAdmin(sessionId);
    String id = ("productservice-" + nextId++);
    categories.put(id, new Category(id, name, true));
    return id;
  }

  /** Returns only active category values without exposing internal storage. */
  public List<Category> categories() {
    List<Category> result = new ArrayList<>();
    for (Category category : categories.values()) {
      if (category.active()) {
        result.add(category);
      }
    }
    return result;
  }

  /** Creates a validated product in an existing active category; requires admin access. */
  public String createProduct(String sessionId, ProductData data) {
    User admin = auth.requireAdmin(sessionId);
    requireCategory(data.categoryId());
    String id = ("productservice-" + nextId++);
    products.put(id, new Product(id, data));
    logStock(id, admin.id(), 0, data.stock(), "Product creation");
    return id;
  }

  /** Replaces product data after validating the category and nonnegative stock constraint. */
  public void editProduct(String sessionId, String productId, ProductData data) {
    User admin = auth.requireAdmin(sessionId);
    Product product = requireProduct(productId);
    requireCategory(data.categoryId());
    int before = product.data().stock();
    product.edit(data);
    if (before != data.stock()) {
      logStock(productId, admin.id(), before, data.stock(), "Edit");
    }
  }

  /** Disables further purchases without changing historical order lines. */
  public void deactivateProduct(String sessionId, String productId) {
    auth.requireAdmin(sessionId);
    requireProduct(productId).deactivate();
  }

  /** Returns immutable product details, including its active flag and aggregate rating. */
  public ProductView detail(String productId) {
    return view(requireProduct(productId));
  }

  /** Returns active products satisfying the query, filters and selected ordering. */
  public List<ProductView> search(String query, ProductFilter filter, SortOrder sortOrder) {
    String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    if (term.length() > Rules.MAX_SEARCH_LENGTH) {
      throw new IllegalArgumentException("Search maximum is 100");
    }
    Objects.requireNonNull(filter);
    Objects.requireNonNull(sortOrder);
    if (filter.categoryId() != null) {
      requireCategory(filter.categoryId());
    }
    List<ProductView> result = new ArrayList<>();
    for (Product product : products.values()) {
      if (product.active()) {
        ProductView value = view(product);
        String text =
            (value.data().name() + " " + value.data().description()).toLowerCase(Locale.ROOT);
        if (text.contains(term) && matches(value, filter)) {
          result.add(value);
        }
      }
    }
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
    return result;
  }

  private int compareProducts(ProductView first, ProductView second, SortOrder sortOrder) {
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

  private boolean matches(ProductView value, ProductFilter filter) {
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

  /** Returns current stock; requires admin access. */
  public List<StockView> inventory(String sessionId) {
    auth.requireAdmin(sessionId);
    List<StockView> result = new ArrayList<>();
    for (Product product : products.values()) {
      result.add(new StockView(product.id(), product.data().name(), product.data().stock()));
    }
    return result;
  }

  /** Adjusts physical stock and records an audit entry. */
  public void adjustStock(String sessionId, String productId, int delta, String reason) {
    User admin = auth.requireAdmin(sessionId);
    Product product = requireProduct(productId);
    String validReason = Rules.text(reason, "Reason", Rules.MAX_REASON_LENGTH);
    ProductData old = product.data();
    int next = Math.addExact(old.stock(), delta);
    product.edit(
        new ProductData(
            old.name(),
            old.description(),
            old.brand(),
            old.price(),
            next,
            old.categoryId(),
            old.images()));
    logStock(productId, admin.id(), old.stock(), next, validReason);
  }

  /** Returns an immutable stock audit history; requires administrator access. */
  public List<StockChange> stockChanges(String sessionId) {
    auth.requireAdmin(sessionId);
    return java.util.Collections.unmodifiableList(new java.util.ArrayList<>(stockChanges));
  }

  /** Returns public reviews with pseudonyms and no contact information. */
  public List<ReviewView> reviews(String productId) {
    requireProduct(productId);
    List<ReviewView> result = new ArrayList<>();
    for (Review review : reviews.values()) {
      if (review.productId().equals(productId)) {
        result.add(
            new ReviewView(review.id(), review.displayName(), review.text(), review.rating()));
      }
    }
    return result;
  }

  void saveReview(Review review) {
    reviews.put(review.userId() + ":" + review.productId(), review);
  }

  Review existingReview(String userId, String productId) {
    return reviews.get(userId + ":" + productId);
  }

  Product requireProduct(String id) {
    Product product = products.get(id);
    if (product == null) {
      throw new IllegalArgumentException("Product not found");
    }
    return product;
  }

  void logStock(String productId, String actorId, int before, int after, String reason) {
    stockChanges.add(new StockChange(productId, actorId, before, after, reason, Instant.now()));
  }

  private void requireCategory(String categoryId) {
    Category category = categories.get(categoryId);
    if (category == null || !category.active()) {
      throw new IllegalArgumentException("Active category required");
    }
  }

  private ProductView view(Product product) {
    int count = 0;
    int sum = 0;
    for (Review review : reviews.values()) {
      if (review.productId().equals(product.id()) && review.rating() != null) {
        count++;
        sum += review.rating();
      }
    }
    double average = count == 0 ? 0 : (double) sum / count;
    return new ProductView(
        product.id(),
        product.data(),
        product.active(),
        product.availableStock(),
        product.sold(),
        average,
        product.createdAt());
  }
}
