package ir.aut.shop.cli;

import ir.aut.shop.model.Address;
import ir.aut.shop.model.Money;
import ir.aut.shop.model.OrderStatus;
import ir.aut.shop.model.ProductData;
import ir.aut.shop.model.ProductFilter;
import ir.aut.shop.model.SortOrder;
import ir.aut.shop.service.AuthService;
import ir.aut.shop.service.CartService;
import ir.aut.shop.service.OrderService;
import ir.aut.shop.service.PaymentService;
import ir.aut.shop.service.ProductService;
import ir.aut.shop.service.ReviewService;
import ir.aut.shop.service.UserService;
import java.io.PrintStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Consumer;

/** Terminal presentation; all authorization and business checks remain in services. */
public final class ShopCli {
  private final Scanner input;
  private final PrintStream output;
  private final AuthService auth;
  private final UserService users;
  private final ProductService products;
  private final CartService carts;
  private final OrderService orders;
  private final PaymentService payments;
  private final ReviewService reviews;
  private final Consumer<Boolean> paymentOutcome;
  private String sessionId;
  private boolean running = true;

  public ShopCli(
      Scanner input,
      PrintStream output,
      AuthService auth,
      UserService users,
      ProductService products,
      CartService carts,
      OrderService orders,
      PaymentService payments,
      ReviewService reviews,
      Consumer<Boolean> paymentOutcome) {
    this.input = input;
    this.output = output;
    this.auth = auth;
    this.users = users;
    this.products = products;
    this.carts = carts;
    this.orders = orders;
    this.payments = payments;
    this.reviews = reviews;
    this.paymentOutcome = paymentOutcome;
  }

  public void run() {
    output.println("Online Shop | IRR | in-memory teaching application");
    output.println("Payment and recovery delivery are local simulators. Type help.");
    while (running && input.hasNextLine()) {
      try {
        execute(input.nextLine().trim());
      } catch (NoSuchElementException exception) {
        running = false;
      } catch (IllegalArgumentException
          | IllegalStateException
          | SecurityException
          | ArithmeticException exception) {
        output.println("Error: " + exception.getMessage());
      }
      if (running) {
        output.print("shop> ");
      }
    }
  }

  /** Dispatches a command to the matching presentation group. */
  private void execute(String command) {
    if (command.isEmpty()) {
      return;
    }
    if (command.equals("help")) {
      help();
      return;
    }
    if (command.equals("exit")) {
      running = false;
      return;
    }
    if (executeAccountCommand(command)
        || executeAddressCommand(command)
        || executeCatalogCommand(command)
        || executeCartCommand(command)
        || executeOrderCommand(command)
        || executePaymentCommand(command)
        || executeFeedbackCommand(command)
        || executeProductAdminCommand(command)
        || executeInventoryAdminCommand(command)
        || executeOrderAdminCommand(command)) {
      return;
    }
    output.println("Unknown command; type help");
  }

  /** Handles account commands; returns whether a command was handled. */
  private boolean executeAccountCommand(String command) {
    switch (command) {
      case "register":
        register();
        return true;
      case "login":
        login();
        return true;
      case "logout":
        logout();
        return true;
      case "reset-request":
        requestPasswordReset();
        return true;
      case "reset-confirm":
        confirmPasswordReset();
        return true;
      case "profile":
        output.println(users.profile(sessionId));
        return true;
      case "profile-edit":
        editProfile();
        return true;
      default:
        return false;
    }
  }

  /** Handles address commands; returns whether a command was handled. */
  private boolean executeAddressCommand(String command) {
    switch (command) {
      case "address-add":
        addAddress();
        return true;
      case "address-edit":
        editAddress();
        return true;
      case "address-delete":
        users.deleteAddress(sessionId, ask("Address id"));
        return true;
      default:
        return false;
    }
  }

  /** Handles catalog commands; returns whether a command was handled. */
  private boolean executeCatalogCommand(String command) {
    switch (command) {
      case "categories":
        show(products.categories());
        return true;
      case "category-products":
        categoryProducts();
        return true;
      case "products":
        show(products.search("", ProductFilter.all(), SortOrder.NEWEST));
        return true;
      case "search":
        search();
        return true;
      case "product":
        product();
        return true;
      case "reviews":
        show(products.reviews(ask("Product id")));
        return true;
      default:
        return false;
    }
  }

  /** Handles cart commands; returns whether a command was handled. */
  private boolean executeCartCommand(String command) {
    switch (command) {
      case "cart-add":
        addCartProduct();
        return true;
      case "cart-set":
        changeCartQuantity();
        return true;
      case "cart-remove":
        carts.removeProduct(sessionId, ask("Product id"));
        return true;
      case "cart-clear":
        carts.clear(sessionId);
        return true;
      case "cart":
        output.println(carts.view(sessionId));
        return true;
      default:
        return false;
    }
  }

  /** Handles order commands; returns whether a command was handled. */
  private boolean executeOrderCommand(String command) {
    switch (command) {
      case "checkout":
        output.println("Order created; cart cleared: " + orders.beginCheckout(sessionId));
        return true;
      case "order-address":
        selectOrderAddress();
        return true;
      case "order":
        output.println(orders.detail(sessionId, ask("Order id")));
        return true;
      case "orders":
        show(orders.myOrders(sessionId));
        return true;
      default:
        return false;
    }
  }

  /** Handles payment commands; returns whether a command was handled. */
  private boolean executePaymentCommand(String command) {
    switch (command) {
      case "pay":
        pay();
        return true;
      case "payment-verify":
        verifyPayment();
        return true;
      case "payment-history":
        show(payments.history(sessionId, ask("Order id")));
        return true;
      default:
        return false;
    }
  }

  /** Handles feedback commands; returns whether a command was handled. */
  private boolean executeFeedbackCommand(String command) {
    switch (command) {
      case "comment":
        addComment();
        return true;
      case "rate":
        rateProduct();
        return true;
      default:
        return false;
    }
  }

  /** Handles product admin commands; returns whether a command was handled. */
  private boolean executeProductAdminCommand(String command) {
    switch (command) {
      case "admin-category":
        output.println("Category: " + products.createCategory(sessionId, ask("Name")));
        return true;
      case "admin-create":
        createProduct();
        return true;
      case "admin-edit":
        editProduct();
        return true;
      case "admin-deactivate":
        products.deactivateProduct(sessionId, ask("Product id"));
        return true;
      default:
        return false;
    }
  }

  /** Handles inventory admin commands; returns whether a command was handled. */
  private boolean executeInventoryAdminCommand(String command) {
    switch (command) {
      case "admin-stock":
        show(products.inventory(sessionId));
        return true;
      case "admin-adjust":
        adjustStock();
        return true;
      case "admin-stock-log":
        show(products.stockChanges(sessionId));
        return true;
      default:
        return false;
    }
  }

  /** Handles order admin commands; returns whether a command was handled. */
  private boolean executeOrderAdminCommand(String command) {
    switch (command) {
      case "admin-orders":
        adminOrders();
        return true;
      case "admin-advance":
        advanceOrder();
        return true;
      default:
        return false;
    }
  }

  private void register() {
    output.println(
        "Created user: "
            + auth.register(
                ask("Full name"),
                ask("Email (blank if phone only)"),
                ask("Phone (blank if email only)"),
                password()));
  }

  private void logout() {
    auth.logout(sessionId);
    sessionId = null;
    output.println("Logged out");
  }

  private void requestPasswordReset() {
    auth.requestPasswordReset(ask("Registered email or phone"));
  }

  private void confirmPasswordReset() {
    auth.resetPassword(ask("Recovery code"), password());
  }

  private void editProfile() {
    users.updateProfile(sessionId, ask("Full name"), ask("Email"), ask("Phone"));
  }

  private void editAddress() {
    users.editAddress(sessionId, ask("Address id"), address(), yes("Default?"));
  }

  private void categoryProducts() {
    show(
        products.search(
            "",
            new ProductFilter(ask("Category id"), null, null, null, null, false),
            SortOrder.NEWEST));
  }

  private void addCartProduct() {
    carts.addProduct(sessionId, ask("Product id"), integer("Quantity to add"));
  }

  private void changeCartQuantity() {
    carts.changeQuantity(sessionId, ask("Product id"), integer("New quantity"));
  }

  private void selectOrderAddress() {
    orders.selectAddress(sessionId, ask("Order id"), ask("Address id"));
  }

  private void verifyPayment() {
    output.println(payments.verifyPayment(sessionId, ask("Payment reference")));
  }

  private void addComment() {
    reviews.addComment(sessionId, ask("Purchased product id"), ask("Comment"));
  }

  private void rateProduct() {
    reviews.rateProduct(sessionId, ask("Purchased product id"), integer("Rating 1..5"));
  }

  private void createProduct() {
    output.println("Product: " + products.createProduct(sessionId, productData()));
  }

  private void editProduct() {
    products.editProduct(sessionId, ask("Product id"), productData());
  }

  private void adjustStock() {
    products.adjustStock(
        sessionId, ask("Product id"), integer("Stock delta (+ or -)"), ask("Reason"));
  }

  private void advanceOrder() {
    orders.advance(
        sessionId,
        ask("Order id"),
        OrderStatus.valueOf(ask("Next status: PROCESSING / SHIPPED / DELIVERED")));
  }

  private void login() {
    String newSession = auth.login(ask("Email or phone"), password());
    if (sessionId != null) {
      auth.logout(sessionId);
    }
    sessionId = newSession;
    output.println("Login successful");
  }

  private void addAddress() {
    output.println("Address: " + users.addAddress(sessionId, address(), yes("Default?")));
  }

  private Address address() {
    return new Address(
        ask("Recipient"),
        ask("Phone"),
        ask("Country"),
        ask("City"),
        ask("Street"),
        ask("Postal code"),
        ask("Title"));
  }

  private ProductData productData() {
    String name = ask("Name");
    String description = ask("Description");
    String brand = ask("Brand");
    Money price = Money.of(ask("Price IRR"));
    int stock = integer("Physical stock");
    String categoryId = ask("Category id");
    List<String> images = new java.util.ArrayList<>();
    String[] references = ask("Image paths/URLs separated by comma; blank allowed").split(",");
    for (String reference : references) {
      if (!reference.trim().isEmpty()) {
        images.add(reference.trim());
      }
    }
    return new ProductData(name, description, brand, price, stock, categoryId, images);
  }

  private void product() {
    String id = ask("Product id");
    output.println(products.detail(id));
    show(products.reviews(id));
  }

  private void search() {
    String query = ask("Search query; blank = all");
    String category = optional(ask("Category id; blank = all"));
    Money minimum = optionalMoney(ask("Minimum price; blank = none"));
    Money maximum = optionalMoney(ask("Maximum price; blank = none"));
    String brand = optional(ask("Brand; blank = all"));
    String rating = ask("Minimum rating 1..5; blank = none");
    ProductFilter filter =
        new ProductFilter(
            category,
            minimum,
            maximum,
            brand,
            rating.isEmpty() ? null : Integer.valueOf(rating),
            yes("In stock only?"));
    SortOrder sort =
        SortOrder.valueOf(ask("CHEAPEST / MOST_EXPENSIVE / NEWEST / MOST_POPULAR / TOP_RATED"));
    show(products.search(query, filter, sort));
  }

  private void pay() {
    String orderId = ask("Order id");
    orders.detail(sessionId, orderId);
    paymentOutcome.accept(yes("SIMULATOR: successful bank response?"));
    String reference = payments.startPayment(sessionId, orderId);
    output.println("Payment reference: " + reference);
    output.println(payments.verifyPayment(sessionId, reference));
  }

  private void adminOrders() {
    String status =
        ask("Status or blank for all: AWAITING_PAYMENT / PAID / PROCESSING / SHIPPED / DELIVERED");
    show(orders.allOrders(sessionId, status.isEmpty() ? null : OrderStatus.valueOf(status)));
  }

  private void help() {
    output.println(
        "Account: register login logout reset-request reset-confirm profile profile-edit");
    output.println("Addresses: address-add address-edit address-delete (profile lists ids)");
    output.println("Catalog: categories category-products products search product reviews");
    output.println("Cart: cart-add cart-set cart-remove cart-clear cart");
    output.println("Orders: checkout order-address order orders");
    output.println("Payments: pay payment-history payment-verify");
    output.println("Feedback: comment rate");
    output.println("Admin: admin-category admin-create admin-edit admin-deactivate");
    output.println("Admin: admin-stock admin-adjust admin-stock-log admin-orders admin-advance");
    output.println("exit (all data is lost on application shutdown)");
  }

  private String ask(String prompt) {
    output.print(prompt + ": ");
    if (!input.hasNextLine()) {
      throw new NoSuchElementException("End of input");
    }
    return input.nextLine().trim();
  }

  private String password() {
    java.io.Console console = System.console();
    if (console != null) {
      char[] value = console.readPassword("Password (8..128 characters): ");
      if (value == null) {
        throw new NoSuchElementException("End of input");
      }
      try {
        return new String(value);
      } finally {
        java.util.Arrays.fill(value, '\0');
      }
    }
    return ask("Password (visible in IDE/piped mode)");
  }

  private int integer(String prompt) {
    return Integer.parseInt(ask(prompt));
  }

  private boolean yes(String prompt) {
    String value = ask(prompt + " y/n");
    if (value.equalsIgnoreCase("y")) {
      return true;
    }
    if (value.equalsIgnoreCase("n")) {
      return false;
    }
    throw new IllegalArgumentException("Enter y or n");
  }

  private String optional(String value) {
    return value.isEmpty() ? null : value;
  }

  private Money optionalMoney(String value) {
    return value.isEmpty() ? null : Money.of(value);
  }

  private void show(List<?> values) {
    if (values.isEmpty()) {
      output.println("No results found");
    } else {
      for (Object value : values) {
        output.println(value);
      }
    }
  }
}
