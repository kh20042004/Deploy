package fit.hutech.spring.controllers;

import fit.hutech.spring.daos.Cart;
import fit.hutech.spring.daos.Item;
import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.services.BookService;
import fit.hutech.spring.services.CartService;
import fit.hutech.spring.services.UserService;
import javax.servlet.http.HttpSession;
import javax.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final UserService userService;
    private final BookService bookService;

    @GetMapping
    public String showCart(HttpSession session, @NotNull Model model) {
        var cart = cartService.getCart(session);
        // Xóa sản phẩm không còn tồn tại trong DB & cập nhật giá mới nhất
        cart.getCartItems().removeIf(item -> bookService.getBookById(item.getBookId()).isEmpty());
        for (Item item : cart.getCartItems()) {
            bookService.getBookById(item.getBookId()).ifPresent(book -> {
                item.setPrice(book.getPrice());
                item.setBookName(book.getTitle());
            });
        }
        cartService.updateCart(session, cart);
        model.addAttribute("cart", cart);
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("totalQuantity", cartService.getSumQuantity(session));
        return "book/cart";
    }

    @PostMapping("/add-to-cart")
    public String addToCart(HttpSession session,
                            @RequestParam long id,
                            @RequestParam String name,
                            @RequestParam double price,
                            @RequestParam(defaultValue = "1") int quantity,
                            RedirectAttributes redirectAttributes) {
        // Kiểm tra tồn kho
        if (!bookService.getBookById(id).map(b -> b.getQuantity() >= quantity).orElse(false)) {
            var book = bookService.getBookById(id).orElse(null);
            int available = book != null ? book.getQuantity() : 0;
            redirectAttributes.addFlashAttribute("error",
                "Sách '" + name + "' chỉ còn " + available + " cuốn trong kho");
            return "redirect:/books";
        }
        var cart = cartService.getCart(session);
        cart.addItems(new Item(id, name, price, quantity));
        cartService.updateCart(session, cart);
        return "redirect:/books";
    }

    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(HttpSession session, @PathVariable Long id) {
        var cart = cartService.getCart(session);
        cart.removeItems(id);
        cartService.updateCart(session, cart);
        return "redirect:/cart";
    }

    @GetMapping("/updateCart/{id}/{quantity}")
    public String updateCart(HttpSession session,
                             @PathVariable Long id,
                             @PathVariable int quantity,
                             Model model) {
        var cart = cartService.getCart(session);
        cart.updateItems(id, quantity);
        cartService.updateCart(session, cart);
        return "redirect:/cart";
    }

    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.removeCart(session);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            var invoice = cartService.saveCart(session, user);
            if (invoice != null) {
                redirectAttributes.addFlashAttribute("checkoutSuccess", true);
                redirectAttributes.addFlashAttribute("orderId", invoice.getId());
            }
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }
}
