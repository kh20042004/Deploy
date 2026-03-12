package fit.hutech.spring.controllers;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.services.BookService;
import fit.hutech.spring.services.FavoriteService;
import fit.hutech.spring.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final BookService bookService;
    private final UserService userService;

    @GetMapping
    public String showFavorites(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) return "redirect:/login";

        model.addAttribute("favorites", favoriteService.getUserFavorites(user));
        return "book/favorites";
    }

    @PostMapping("/toggle/{bookId}")
    public String toggleFavorite(@PathVariable Long bookId,
                                  @RequestParam(required = false) String returnUrl,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  RedirectAttributes redirectAttributes) {
        Book book = bookService.getBookById(bookId).orElse(null);
        if (book == null) {
            redirectAttributes.addFlashAttribute("error", "Sách không tồn tại");
            return "redirect:/books";
        }

        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) return "redirect:/login";

        favoriteService.toggleFavorite(user, book);

        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/books/detail/" + bookId;
    }
}
