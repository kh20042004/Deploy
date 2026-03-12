package fit.hutech.spring.controllers;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.Review;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.services.BookService;
import fit.hutech.spring.services.ReviewService;
import fit.hutech.spring.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final BookService bookService;
    private final UserService userService;

    @PostMapping("/add")
    public String addReview(@RequestParam Long bookId,
                            @RequestParam Integer rating,
                            @RequestParam(required = false) String comment,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        Book book = bookService.getBookById(bookId).orElse(null);
        if (book == null) {
            redirectAttributes.addFlashAttribute("error", "Sách không tồn tại");
            return "redirect:/books";
        }

        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        // Kiểm tra user đã mua sách này chưa
        if (!reviewService.hasUserPurchased(user, book)) {
            redirectAttributes.addFlashAttribute("error", "Bạn cần mua sách này trước khi đánh giá!");
            return "redirect:/books/detail/" + bookId;
        }

        // Validate rating
        if (rating < 1 || rating > 5) {
            redirectAttributes.addFlashAttribute("error", "Số sao phải từ 1 đến 5");
            return "redirect:/books/detail/" + bookId;
        }

        Review review = Review.builder()
                .rating(rating)
                .comment(comment != null ? comment.trim() : null)
                .user(user)
                .book(book)
                .build();

        reviewService.saveReview(review);
        redirectAttributes.addFlashAttribute("success", "Đánh giá của bạn đã được lưu!");
        return "redirect:/books/detail/" + bookId;
    }

    @PostMapping("/delete/{id}")
    public String deleteReview(@PathVariable Long id,
                               @RequestParam Long bookId,
                               RedirectAttributes redirectAttributes) {
        reviewService.deleteReview(id);
        redirectAttributes.addFlashAttribute("success", "Đã xóa đánh giá");
        return "redirect:/books/detail/" + bookId;
    }
}
