package fit.hutech.spring.controllers;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.services.*;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final ImageUploadService imageUploadService;
    private final ReviewService reviewService;
    private final FavoriteService favoriteService;
    private final UserService userService;

    @GetMapping
    public String showAllBooks(
            @NotNull Model model,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @AuthenticationPrincipal UserDetails userDetails) {
        var books = bookService.getAllBooks(pageNo, pageSize, sortBy);
        model.addAttribute("books", books);
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("totalPages", books.size() / pageSize);

        // Load favorite status cho user hiện tại
        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
            if (user != null) {
                var favoriteBookIds = new java.util.HashSet<Long>();
                for (Book b : books) {
                    if (favoriteService.isFavorited(user, b)) {
                        favoriteBookIds.add(b.getId());
                    }
                }
                model.addAttribute("favoriteBookIds", favoriteBookIds);
            }
        }
        return "book/list";
    }

    @GetMapping("/detail/{id}")
    public String bookDetail(@PathVariable Long id, Model model,
                              @AuthenticationPrincipal UserDetails userDetails) {
        var book = bookService.getBookById(id).orElse(null);
        if (book == null) return "redirect:/books";

        model.addAttribute("book", book);
        model.addAttribute("reviews", reviewService.getReviewsByBook(book));
        model.addAttribute("avgRating", reviewService.getAverageRating(book));
        model.addAttribute("reviewCount", reviewService.getReviewCount(book));

        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
            if (user != null) {
                model.addAttribute("isFavorited", favoriteService.isFavorited(user, book));
                model.addAttribute("userReview", reviewService.getUserReview(user, book).orElse(null));
                model.addAttribute("hasReviewed", reviewService.hasUserReviewed(user, book));
                model.addAttribute("hasUserPurchased", reviewService.hasUserPurchased(user, book));
            }
        }
        return "book/detail";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/add";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addBook(@Valid @ModelAttribute("book") Book book,
                          BindingResult bindingResult,
                          @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/add";
        }

        // Upload ảnh
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String filename = imageUploadService.uploadImage(imageFile);
                book.setImageUrl(filename);
            } catch (IllegalArgumentException e) {
                model.addAttribute("errors", new String[]{e.getMessage()});
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/add";
            } catch (IOException e) {
                model.addAttribute("errors", new String[]{"Lỗi khi upload ảnh. Vui lòng thử lại."});
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/add";
            }
        }

        bookService.addBook(book);
        redirectAttributes.addFlashAttribute("success", "Thêm sách thành công!");
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editBookForm(@PathVariable long id, Model model) {
        var book = bookService.getBookById(id).orElse(null);
        model.addAttribute("book", book != null ? book : new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/edit";
    }

    @PostMapping("/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editBook(@Valid @ModelAttribute("book") Book book,
                           BindingResult bindingResult,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/edit";
        }

        // Upload ảnh mới
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                // Xóa ảnh cũ
                var existingBook = bookService.getBookById(book.getId()).orElse(null);
                if (existingBook != null && existingBook.getImageUrl() != null) {
                    imageUploadService.deleteImage(existingBook.getImageUrl());
                }
                String filename = imageUploadService.uploadImage(imageFile);
                book.setImageUrl(filename);
            } catch (IllegalArgumentException e) {
                model.addAttribute("errors", new String[]{e.getMessage()});
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/edit";
            } catch (IOException e) {
                model.addAttribute("errors", new String[]{"Lỗi khi upload ảnh. Vui lòng thử lại."});
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/edit";
            }
        } else {
            // Giữ ảnh cũ nếu không upload ảnh mới
            var existingBook = bookService.getBookById(book.getId()).orElse(null);
            if (existingBook != null) {
                book.setImageUrl(existingBook.getImageUrl());
            }
        }

        bookService.updateBook(book);
        redirectAttributes.addFlashAttribute("success", "Cập nhật sách thành công!");
        return "redirect:/books";
    }

    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteBook(@PathVariable long id, RedirectAttributes redirectAttributes) {
        var book = bookService.getBookById(id).orElse(null);
        if (book != null) {
            // Xóa ảnh
            if (book.getImageUrl() != null) {
                imageUploadService.deleteImage(book.getImageUrl());
            }
            bookService.deleteBookById(id);
            redirectAttributes.addFlashAttribute("success", "Đã xóa sách thành công!");
        }
        return "redirect:/books";
    }

    @GetMapping("/search")
    public String searchBooks(
            @NotNull Model model,
            @RequestParam("keyword") String keyword,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy) {
        model.addAttribute("books", bookService.searchBooks(keyword, pageNo, pageSize, sortBy));
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("totalPages", bookService.searchBooks(keyword, pageNo, pageSize, sortBy).size() / pageSize);
        return "book/list";
    }
}
