package ir.aut.shop;

import ir.aut.shop.cli.ConsoleRecoveryDelivery;
import ir.aut.shop.cli.ShopCli;
import ir.aut.shop.model.Money;
import ir.aut.shop.model.ProductData;
import ir.aut.shop.model.Rules;
import ir.aut.shop.service.AuthService;
import ir.aut.shop.service.CartService;
import ir.aut.shop.service.OrderService;
import ir.aut.shop.service.PaymentService;
import ir.aut.shop.service.ProductService;
import ir.aut.shop.service.ReviewService;
import ir.aut.shop.service.SimulatedPaymentGateway;
import ir.aut.shop.service.UserService;
import java.util.Scanner;

/** Application entry point and construction of the service dependencies. */
public final class Main {
  private Main() {}

  public static void main(String[] args) {
    Scanner input = new Scanner(System.in);
    System.out.print("Choose initial administrator password (8..128 characters): ");
    if (!input.hasNextLine()) {
      return;
    }
    String adminPassword = input.nextLine();
    if (adminPassword.length() < Rules.MIN_PASSWORD_LENGTH
        || adminPassword.length() > Rules.MAX_PASSWORD_LENGTH) {
      System.err.println("Invalid administrator password length.");
      return;
    }
    AuthService auth = new AuthService(new ConsoleRecoveryDelivery(System.out));
    auth.bootstrapAdmin("Store Administrator", "admin@shop.local", adminPassword);
    UserService users = new UserService(auth);
    ProductService products = new ProductService(auth);
    CartService carts = new CartService(auth, products);
    OrderService orders = new OrderService(auth, users, products, carts);
    SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();
    PaymentService payments = new PaymentService(orders, gateway);
    ReviewService reviews = new ReviewService(auth, products, orders);
    String admin = auth.login("admin@shop.local", adminPassword);
    String category = products.createCategory(admin, "Electronics");
    products.createProduct(
        admin,
        new ProductData(
            "Laptop",
            "Portable computer",
            "Example",
            Money.of("50000000"),
            10,
            category,
            java.util.Arrays.asList("images/laptop.png")));
    products.createProduct(
        admin,
        new ProductData(
            "Mouse",
            "Wireless mouse",
            "Example",
            Money.of("500000"),
            30,
            category,
            java.util.Arrays.asList("images/mouse.png")));
    auth.logout(admin);
    new ShopCli(
            input,
            System.out,
            auth,
            users,
            products,
            carts,
            orders,
            payments,
            reviews,
            gateway::nextOutcome)
        .run();
  }
}
