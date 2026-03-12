package fit.hutech.spring.controllers;

import fit.hutech.spring.services.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final BookService bookService;

    @GetMapping("/")
    public String home(Model model) {
        // Lấy 8 sách mới nhất hiển thị trên trang chủ
        var books = bookService.getAllBooks(0, 8, "id");
        model.addAttribute("books", books);
        return "home/index";
    }
}
