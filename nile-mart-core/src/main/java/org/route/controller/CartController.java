package org.route.controller;

import lombok.RequiredArgsConstructor;
import org.route.cart.CartRegistry;
import org.route.cart.ShoppingCart;
import org.route.common.exceptions.StoreException;
import org.route.controller.form.AddItemForm;
import org.route.controller.form.NewCartForm;
import org.route.model.Customer;
import org.route.model.Product;
import org.route.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CartController {

    private final CartRegistry cartRegistry;
    private final ProductService productService;

    @GetMapping("/carts")
    public String list(Model model) {
        model.addAttribute("carts", cartRegistry.views());
        return "carts/list";
    }

    @GetMapping("/carts/new")
    public String newForm(Model model) {
        model.addAttribute("form", new NewCartForm());
        return "carts/new";
    }

    @PostMapping("/carts")
    public String create(@ModelAttribute("form") NewCartForm form, RedirectAttributes redirectAttributes) {
        Customer customer = new Customer(form.getFullName(), form.getPhone(), form.getEmail());
        ShoppingCart cart = cartRegistry.open(customer);
        redirectAttributes.addFlashAttribute("message", "Cart " + cart.getNumber()
                + " created for " + customer.fullName() + "."
        );
        return "redirect:/carts/" + cart.getNumber();
    }

    @GetMapping("/carts/{number}")
    public String view(@PathVariable("number") int number, Model model) {
        model.addAttribute("cart", cartRegistry.get(number).view());
        model.addAttribute("products", productService.search(p -> p.getStockQuantity() > 0));
        return "carts/view";
    }

    @PostMapping("/carts/items")
    public String addItem(@ModelAttribute AddItemForm form, RedirectAttributes redirectAttributes) {
        if (form.getCartNumber() == null) {
            throw new StoreException("Choose a cart.");
        }
        if (form.getSku() == null || form.getSku().isBlank()) {
            throw new StoreException("Choose a product.");
        }
        if (form.getQuantity() == null) {
            throw new StoreException("Enter a quantity.");
        }

        int cartNumber = form.getCartNumber();
        String sku = form.getSku().trim();
        int qty = form.getQuantity();

        cartRegistry.get(cartNumber).addItem(sku, qty);
        Product product = productService.findBySku(sku);
        redirectAttributes.addFlashAttribute("message", "Added " + qty
                + " x " + product.getName() + " to cart " + cartNumber + "."
        );
        return "redirect:/carts/" + cartNumber;
    }
}
