package org.route.console;

import lombok.RequiredArgsConstructor;
import org.route.cart.CartView;
import org.route.cart.LineView;
import org.route.cart.ShoppingCart;
import org.route.checkout.CheckoutService;
import org.route.checkout.Quote;
import org.route.common.Check;
import org.route.common.Money;
import org.route.common.exceptions.NotFoundException;
import org.route.common.exceptions.StoreException;
import org.route.model.Customer;
import org.route.model.Governorate;
import org.route.model.Order;
import org.route.model.Product;
import org.route.service.ProductService;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class StoreConsole {

    private final Supplier<ShoppingCart> cartFactory;
    private final ProductService productService;
    private final CheckoutService checkoutService;

    private final Map<Integer, ShoppingCart> carts = new LinkedHashMap<>(); // keeps console carts in the same insertion order
    private int nextCartNumber = 1;

    public void run() {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            System.out.println("Choose an option: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();
            if("0".equals(choice)) {
                break;
            }
            try {
                switch (choice) {
                    case "1" -> showProducts();
                    case "2" -> createCart(scanner);
                    case "3" -> addProductToCart(scanner);
                    case "4" -> showCart(scanner);
                    case "5" -> checkoutCart(scanner);
                    default -> System.out.println("Invalid option. Please choose 0-5");
                }
            } catch (StoreException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n========== NILEMART ==========");
        System.out.println("1. Show products");
        System.out.println("2. Create a cart");
        System.out.println("3. Add a product to a cart");
        System.out.println("4. Show a cart");
        System.out.println("5. Check out a cart");
        System.out.println("0. Exit");
    }

    private void showProducts() {
        productService.groupByCategory().forEach((category, products) -> {
            System.out.println("\n[" + category.getLabel() +"]");
            for (Product product : products) {
                String stock = product.getStockQuantity() == 0 ? "Out of Stock" : product.getStockQuantity() + " in stock";
                System.out.printf(" %-12s | %-28s | %10s EGP | %s%n",
                        product.getSku(), product.getName(), Money.format(product.getPrice()), stock);
            }
        });
    }

    private void createCart(Scanner scanner) {
        System.out.println("Full name: ");
        String fullName = scanner.nextLine();
        System.out.println("Phone: (11 digits)");
        String phone = scanner.nextLine();
        System.out.println("Email: (optional)");
        String email = scanner.nextLine();

        Customer customer = new Customer(fullName, phone, email);
        ShoppingCart cart = cartFactory.get();
        int number = nextCartNumber++;
        cart.open(number, customer);
        carts.put(number, cart);
        System.out.println("Cart " + number + " created for " + customer.fullName() + ".");
    }

    private void addProductToCart(Scanner scanner) {
        ShoppingCart cart = getCart(readInt(scanner, "Cart number: "));
        System.out.println("Product SKU: ");
        String sku = scanner.nextLine().trim();
        int qty = readInt(scanner, "Quantity: ");

        cart.addItem(sku, qty);
        Product product = productService.findBySku(sku);
        System.out.println("Added " + qty + " x " + product.getName() + " to cart " + cart.getNumber() + ".");
    }

    private void showCart(Scanner scanner) {
        ShoppingCart cart = getCart(readInt(scanner, "Cart number: "));
        CartView view = cart.view();
        System.out.println("\nCart #" + view.number() + " - " + view.customer().fullName() + " (" + view.customer().phone()
                + (view.customer().email() != null ? ", " + view.customer().email() : "") + ")"
        );

        if (view.empty()) {
            System.out.println("This cart is empty.");
            return;
        }

        for (LineView line : view.lines()) {
            System.out.printf(" %-12s | %-28s | x%-2d | %10s EGP%n",
                    line.sku(), line.name(), line.quantity(), Money.format(line.linePrice()));
        }
        System.out.println("Subtotal: " + Money.format(view.subtotal()) + " EGP (" + view.itemCount() + " items)");
    }

    private void checkoutCart(Scanner scanner) {
        ShoppingCart cart = getCart(readInt(scanner, "Cart number: "));
        Governorate governorate = readGovernorate(scanner);

        Quote quote = checkoutService.quote(cart, governorate);
        System.out.println("\n--- Checkout Preview (" + governorate.getLabel() + ") ---");
        System.out.println("Subtotal : " + Money.format(quote.subtotal()) + " EGP");
        System.out.println("VAT      : " + Money.format(quote.vat()) + " EGP");
        System.out.println("Shipping : " + Money.format(quote.shippingFee()) + " EGP");
        System.out.println("Total    : " + Money.format(quote.total()) + " EGP");

        System.out.println("Confirm order? (y/n): ");
        if (!"y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Checkout Cancelled.");
            return;
        }
        Order order = checkoutService.placeOrder(cart, governorate);
        System.out.println("Order " + order.orderNumber() + " placed! Total: " + Money.format(order.total()) + " EGP");
    }

    private ShoppingCart getCart(int number) {
        return Check.found(
                Optional.ofNullable(carts.get(number)),
                () -> new NotFoundException("Cart " + number + " was not found.")
        );
    }

    private int readInt(Scanner scanner, String prompt) {
        System.out.println(prompt);
        String raw = scanner.nextLine().trim();
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new StoreException("Please enter a valid number.");
        }
    }

    private Governorate readGovernorate(Scanner scanner) {
        System.out.println("Governorate: ");
        String raw = scanner.nextLine().trim().toUpperCase().replace(' ', '_');
        try {
            return Governorate.valueOf(raw);
        } catch (IllegalArgumentException e) {
            throw new StoreException("Unknown governorate: " + raw + ".");
        }
    }
}
