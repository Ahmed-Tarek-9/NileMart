# NileMart Answers

## Checkpoint 1

1. `ManualWiring` contained `new StandardPricingService()`. To switch to promotional pricing, I changed `ManualWiring` to pass `new PromotionalPricingService()` into `ProductService`.
2. No, `ProductService` didn't need any edits because it only knows the `PricingService` interface through its constructor, it was not tight-coupled with a specific type of PricingService (Standard or Promotional), so we only pass the PricingService to it.
3. With 60 classes, one main/wiring class ends up owning all 60 `new` calls and figuring out the exact order to create everything. That gets messy fast, which is what Spring's container fixes for us.
4. `Product.equals` and `hashCode` are based on `sku` only. If we change a product's `sku` after putting it in a `HashMap` as a key, its hash code changes, so looking it up later checks the wrong bucket and misses it, even though it exists in a different bucket. That's why `sku` is `final` to be immutable.

## Checkpoint 2

1. Beans that show up in `getBeanDefinitionNames()`: `appConfig`, `inMemoryProductRepository`, `productService`, `standardPricingService`, `promotionalPricingService`, `productController`, `executionLog`, `propertySourcesPlaceholderConfigurer` (plus Spring's own internal beans). Classes that don't show up: `Product`, `Category`, `Money`, `Check`, the exception classes (`StoreException`, `NotFoundException`, `OutOfStockException`), and `Main`, because they are just data, utilities, or the entry point and don't have `@Component` or `@Bean` annotations (not managed by Spring).
2. Without `@Primary`, Spring fails with `NoUniqueBeanDefinitionException` and lists the two matching beans: `promotionalPricingService` and `standardPricingService`.
3. No. `@ComponentScan` only finds the classes and registers bean definitions. Spring creates the objects afterwards when the context refreshes (or later when needed for prototype / `@Lazy` beans).

## Checkpoint 3

1. In `ShippingQuoteService`'s constructor, the first `ShippingCalculator` has no `@Qualifier`, so Spring picks the `@Primary` bean (`ZoneShippingCalculator`). The second has `@Qualifier("freeShipping")`, which overrides `@Primary` for that parameter and injects `FreeShippingCalculator`.
2. If I add a third `ShippingCalculator` bean without `@Primary` or a qualifier, the existing constructor still works because `ZoneShippingCalculator` is still `@Primary` and `FreeShippingCalculator` is named `"freeShipping"`. If `@Primary` were missing (or on two calculators), Spring would throw `NoUniqueBeanDefinitionException`.
3. `shippingQuoteService.quote(Governorate.CAIRO, Money.of("5000.00"))` returns `0.00`, while `shippingQuoteService.quote(Governorate.MATROUH, Money.of("999999.00"))` returns `120.00` because `REMOTE` never gets free shipping.
4. Adding a `PushNotificationSender` (`@Component`, `@Order(3)`) didn't require editing any existing file, since Spring automatically puts every `NotificationSender` bean into `List<NotificationSender>`.

## Checkpoint 4

1. `context.getBean(ProductService.class) == context.getBean(ProductService.class)` prints `true` (singleton), and the same check for `ShoppingCart` prints `false` (because it's prototype, Spring generates a new bean each time it is needed).
2. `InMemoryProductRepository`'s `@PostConstruct` (`Catalog loaded: 8 products.`) prints only once when the singleton bean is created at startup, not on every `getBean` call.
3. A singleton is only constructed once, so injecting a prototype `ShoppingCart` straight into a singleton constructor means every customer would end up sharing that one cart forever. Instead, `CartRegistry` asks Spring for a fresh cart on each `open(...)` call using `ObjectProvider<ShoppingCart>`.
4. If an SKU isn't in the cart yet, `lines.get(sku)` returns `null`. Doing `lines.get(sku) + qty` tries to store `null` into an `int` and throws a `NullPointerException`, while `getOrDefault(sku, 0)` replaces `null` (if found) with `0`.
5. `LinkedHashMap` keeps items in the order the customer added them, `HashMap` has no predictable order.

## Checkpoint 6

1. In `context.getBeanDefinitionNames()`, all 5 controller-layer beans (`productController`, `cartController`, `checkoutController`, `orderController`, `globalExceptionHandler`), `cartRegistry`, and `WebConfig`'s 3 beans (`templateResolver`, `templateEngine`, `thymeleafViewResolver`) are there. `StoreConsole` is not in the list because it's a normal Java object created with `new StoreConsole(...)` in `Main`, not a Spring bean.
2. Inside `CartRegistry.open(Customer)`, the line `ShoppingCart cart = cartProvider.getObject();` asks the Spring container for a new prototype cart for each customer through `ObjectProvider<ShoppingCart>`.
3. `StoreConsole` and the controllers all get the same singleton `CartRegistry` bean from the same ApplicationContext, so a cart opened in the console appears on `/carts`. If `StoreConsole` created its own `new CartRegistry()`, the console and browser would have separate maps and wouldn't see each other's carts.
4. `POST /carts` returns `"redirect:/carts/" + cart.getNumber()` (Post/Redirect/Get) so the browser follows it with a `GET /carts/N`. Pressing F5 just reloads that `GET` safely. If it returned `"carts/view"` directly from the `POST`, pressing F5 would submit the form again and create a duplicate cart.
5. The `synchronized` keyword on `CheckoutService.placeOrder(...)` decides who wins. The first request finishes checkout and clears the cart, and when the second request enters, it hits the error page with `400` (`Cannot check out an empty cart.`) or `409` if it's a different cart and stock ran out.
6. Removing `@Controller` from `CartController` means Spring stops registering its `/carts*` endpoints, so visiting `/carts` shows `404` error page.

## Principles

- **Encapsulation:** `Product` and `ShoppingCart` keep their fields `private`, `ShoppingCart.lines()` returns an unmodifiable map with no setter for quantities, and `open(...)` can only be called once.
- **Abstraction, interfaces:** `ProductService`, `ShippingQuoteService`, and `CheckoutService` talk to `Repository`, `ProductRepository`, `PricingService`, `ShippingCalculator`, and `NotificationSender` through their interfaces, without being tight-coupled to a concrete class.
- **Polymorphism:** `CheckoutService` loops over `List<NotificationSender>`, and `GlobalExceptionHandler` calls `ex.status()` directly on `StoreException` with no `instanceof` or `if/else` checks.
- **Inheritance:** `AbstractNotificationSender` keeps the shared sending logic in a `final send(...)` template method for `SmsNotificationSender` and `EmailNotificationSender`, and `NotFoundException` / `OutOfStockException` extend `StoreException`.
- **Composition over inheritance:** `CheckoutService` extends nothing and works by combining its 5 injected dependencies (`ProductService`, `ShippingQuoteService`, `TaxCalculator`, `OrderRegistry`, and `List<NotificationSender>`).
- **SOLID:** `TaxCalculator` only handles VAT (S); adding another `ShippingCalculator` or `NotificationSender` doesn't touch existing code (O); `ZoneShippingCalculator` and `FreeShippingCalculator` are interchangeable (L); `ShippingCalculator` and `NotificationSender` stay small (I); beans get their dependencies through constructor injection without calling `new` on them (D).
- **Generics:** `Repository<T, ID>` is a generic repository interface, and `Check.found(Optional<T>, Supplier<? extends StoreException>)` is a generic helper for unwrapping optionals.
- **Collections:** `InMemoryProductRepository` and `CartRegistry` use `ConcurrentHashMap` for thread safety, `ShoppingCart` uses `LinkedHashMap` for insertion order, `ProductService` uses `EnumMap` for category order, `Zone` uses `EnumSet`, and `OrderRegistry` uses `CopyOnWriteArrayList` for many reads and few writes.
- **Streams and lambdas:** `ShoppingCart.subtotal()`, `ProductService.groupByCategory()`, `ProductService.search(Predicate)`, and `OrderRegistry.revenue()` use streams and lambdas instead of manual summing or filtering loops.
- **Optional:** `ProductRepository.findBySku` and `OrderRegistry.findByNumber` return `Optional` instead of `null`, and callers unwrap them with `Check.found(...)` rather than `.get()`.
- **Exceptions:** Business rules throw unchecked `StoreException` subclasses with readable full-sentence messages, and `InMemoryProductRepository.loadCatalog()` catches checked `IOException` and wraps it with its cause inside a `StoreException`.
- **Immutability, records:** `Customer`, `Order`, `OrderLine`, `Quote`, `CartView`, and `LineView` are immutable records that validate data, scale money, and copy lists with `List.copyOf` in their compact constructors.
- **Enums:** `Category`, `Zone`, and `Governorate` use enums with fields, constructors, and methods like `Zone.governorates()` instead of string constants.
- **equals, hashCode, toString:** `Product` bases `equals` and `hashCode` only on `sku` (`@EqualsAndHashCode.Include`), which I tested with a `HashSet` in Stage 1.
- **Numbers and BigDecimal:** `Money` scales all amounts to 2 decimals (`HALF_UP`), `ShippingQuoteService` compares amounts with `compareTo` instead of `equals` or `double`, and `CartController.addItem` checks `Integer` form fields for `null` before unboxing.
- **static, final, nested:** `Money` and `Check` are `final` utility classes with private constructors and static members, and fields are `final` unless they need to change.
- **Default methods:** `ProductRepository.findBySku` and `NotificationSender.supports` give default behavior to all implementations without needing a base class.
- **Concurrency:** `CartRegistry`, `OrderRegistry`, `ShoppingCart.addItem`, and `CheckoutService.placeOrder` use `AtomicInteger`, concurrent collections, and `synchronized` so server threads and the console don't step on each other.
- **I/O, try-with-resources:** `InMemoryProductRepository.loadCatalog()` closes its `BufferedReader` with `try-with-resources`, and `Main` closes `WebServer` before the Spring context using `try-with-resources`.
- **Date and time:** `OrderRegistry` uses an injected `Clock` bean from `AppConfig` with `LocalDate.now(clock)` and `DateTimeFormatter.BASIC_ISO_DATE` instead of `LocalDate.now()`.
- **Strings and formatting:** `Money.format` uses `#,##0.00` with `Locale.US`, and `OrderRegistry.nextNumber()` uses `String.format(Locale.US, "NM-%s-%05d", ...)`.
