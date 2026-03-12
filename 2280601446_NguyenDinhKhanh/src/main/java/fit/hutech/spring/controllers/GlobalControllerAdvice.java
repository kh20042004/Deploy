package fit.hutech.spring.controllers;

import fit.hutech.spring.entities.User;
import fit.hutech.spring.services.CartService;
import fit.hutech.spring.services.FavoriteService;
import fit.hutech.spring.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpSession;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {
    private final CartService cartService;
    private final FavoriteService favoriteService;
    private final UserService userService;

    @ModelAttribute
    public void addGlobalAttributes(Model model, HttpSession session) {
        int cartQuantity = cartService.getSumQuantity(session);
        model.addAttribute("cartQuantity", cartQuantity);

        // Số lượng sách yêu thích
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String username = auth.getName();
            userService.findByUsername(username).ifPresent(user -> {
                int favCount = favoriteService.getUserFavorites(user).size();
                model.addAttribute("favoriteCount", favCount);
            });
        }
    }
}
