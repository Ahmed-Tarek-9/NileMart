package org.route.controller;

import lombok.RequiredArgsConstructor;
import org.route.cart.CartRegistry;
import org.route.cart.ShoppingCart;
import org.route.checkout.CheckoutService;
import org.route.checkout.Quote;
import org.route.common.exceptions.StoreException;
import org.route.model.Governorate;
import org.route.model.Order;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CheckoutController {

    private final CartRegistry cartRegistry;
    private final CheckoutService checkoutService;

    @GetMapping("/carts/{number}/checkout")
    public String form(
            @PathVariable("number") int number,
            @RequestParam(value = "governorate", required = false) Governorate governorate,
            Model model
            ) {

        ShoppingCart cart = cartRegistry.get(number);
        Quote quote = (governorate != null) ? checkoutService.quote(cart, governorate) : null;

        model.addAttribute("cart", cart.view());
        model.addAttribute("governorates", Governorate.values());
        model.addAttribute("selected", governorate);
        model.addAttribute("quote", quote);

        return "checkout/form";
    }

    @PostMapping("/carts/{number}/checkout")
    public String place(
            @PathVariable("number") int number,
            @RequestParam(value = "governorate", required = false) Governorate governorate,
            RedirectAttributes redirectAttributes) {

        if (governorate == null) {
            throw new StoreException("Choose a governorate.");
        }

        ShoppingCart cart = cartRegistry.get(number);
        Order order = checkoutService.placeOrder(cart, governorate);
        redirectAttributes.addFlashAttribute("message", "Order " + order.orderNumber()
                + " confirmed."
        );
        return "redirect:/orders/" + order.orderNumber();
    }
}
