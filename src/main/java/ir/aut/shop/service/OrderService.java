package ir.aut.shop.service;

import ir.aut.shop.model.Cart;
import ir.aut.shop.model.Order;
import ir.aut.shop.model.OrderLine;
import ir.aut.shop.model.OrderStatus;
import ir.aut.shop.model.OrderView;
import ir.aut.shop.model.Product;
import ir.aut.shop.model.User;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Coordinates order service operations. */
public final class OrderService implements PurchaseHistory {
  private int nextId = 1;
  private final AuthService auth;
  private final UserService users;
  private final ProductService products;
  private final CartService carts;
  private final Map<String, Order> orders = new LinkedHashMap<>();

  public OrderService(
      AuthService auth, UserService users, ProductService products, CartService carts) {
    this.auth = auth;
    this.users = users;
    this.products = products;
    this.carts = carts;
  }

  /** MODIFIES cart, orders; validates every line before changing anything. */
  public String beginCheckout(String sessionId) {
    User user = auth.requireUser(sessionId);
    Cart cart = carts.ownCart(sessionId);
    List<OrderLine> lines = carts.lines(cart);
    if (lines.isEmpty()) {
      throw new IllegalArgumentException("Cart is empty");
    }
    for (OrderLine line : lines) {
      carts.validateQuantity(line.productId(), line.quantity());
    }
    Order order = new Order(("orderservice-" + nextId++), user.id(), lines);
    orders.put(order.id(), order);
    cart.clear();
    return order.id();
  }

  /** Stores an immutable address value belonging to the authenticated order owner. */
  public void selectAddress(String sessionId, String orderId, String addressId) {
    User user = auth.requireUser(sessionId);
    ownOrder(sessionId, orderId).selectAddress(users.address(user, addressId));
  }

  /** Returns an immutable order snapshot after checking ownership. */
  public OrderView detail(String sessionId, String orderId) {
    return view(ownOrder(sessionId, orderId));
  }

  /** Returns only orders belonging to the authenticated user. */
  public List<OrderView> myOrders(String sessionId) {
    String userId = auth.requireUser(sessionId).id();
    List<OrderView> result = new java.util.ArrayList<>();
    for (Order order : orders.values()) {
      if (order.ownerId().equals(userId)) {
        result.add(view(order));
      }
    }
    return result;
  }

  /** Returns all orders or a status-filtered subset; requires administrator access. */
  public List<OrderView> allOrders(String sessionId, OrderStatus status) {
    auth.requireAdmin(sessionId);
    List<OrderView> result = new java.util.ArrayList<>();
    for (Order order : orders.values()) {
      if (status == null || order.status() == status) {
        result.add(view(order));
      }
    }
    return result;
  }

  /** Applies the next allowed fulfillment transition; requires administrator access. */
  public void advance(String sessionId, String orderId, OrderStatus next) {
    auth.requireAdmin(sessionId);
    requireOrder(orderId).advance(next);
  }

  Order ownOrder(String sessionId, String orderId) {
    String ownerId = auth.requireUser(sessionId).id();
    Order order = requireOrder(orderId);
    if (!ownerId.equals(order.ownerId())) {
      throw new SecurityException("Order access denied");
    }
    return order;
  }

  Order requireOrder(String orderId) {
    Order order = orders.get(orderId);
    if (order == null) {
      throw new IllegalArgumentException("Order not found");
    }
    return order;
  }

  void ensurePurchasable(Order order) {
    order.requirePayable();
    if (order.address() == null) {
      throw new IllegalStateException("Select shipping address");
    }
    for (OrderLine line : order.lines()) {
      Product product = products.requireProduct(line.productId());
      if (!product.active() || line.quantity() > product.availableStock()) {
        throw new IllegalStateException("Product inactive or insufficient stock");
      }
      Math.addExact(product.sold(), line.quantity());
    }
  }

  void confirmPayment(Order order) {
    ensurePurchasable(order);
    for (OrderLine line : order.lines()) {
      Product product = products.requireProduct(line.productId());
      int before = product.data().stock();
      product.consume(line.quantity());
      products.logStock(
          product.id(),
          order.ownerId(),
          before,
          product.data().stock(),
          "Paid order " + order.id());
    }
    order.markPaid();
  }

  @Override
  public boolean hasPurchased(String userId, String productId) {
    for (Order order : orders.values()) {
      if (order.ownerId().equals(userId) && order.status() != OrderStatus.AWAITING_PAYMENT) {
        for (OrderLine line : order.lines()) {
          if (line.productId().equals(productId)) {
            return true;
          }
        }
      }
    }
    return false;
  }

  private OrderView view(Order order) {
    return new OrderView(
        order.id(),
        order.ownerId(),
        order.lines(),
        order.total(),
        order.address(),
        order.status(),
        order.createdAt());
  }
}
