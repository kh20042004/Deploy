package fit.hutech.spring.services;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.repositories.IBookRepository;
import fit.hutech.spring.repositories.ICategoryRepository;
import javax.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = {Exception.class, Throwable.class})
public class BookService {
    private final IBookRepository bookRepository;
    private final ICategoryRepository categoryRepository;

    public List<Book> getAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return bookRepository.findAll(PageRequest.of(pageNo, pageSize, Sort.by(sortBy))).getContent();
    }

    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    public void addBook(Book book) {
        // Convert ISBN rỗng thành null để tránh lỗi unique constraint
        if (book.getIsbn() != null && book.getIsbn().trim().isEmpty()) {
            book.setIsbn(null);
        }
        // Load category từ database nếu có category ID
        if (book.getCategory() != null && book.getCategory().getId() != null) {
            var category = categoryRepository.findById(book.getCategory().getId()).orElse(null);
            book.setCategory(category);
        }
        bookRepository.save(book);
    }

    public void updateBook(@NotNull Book book) {
        Book existingBook = bookRepository.findById(book.getId())
                .orElse(null);
        Objects.requireNonNull(existingBook).setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPrice(book.getPrice());
        existingBook.setImageUrl(book.getImageUrl());
        existingBook.setIsbn(book.getIsbn() != null && book.getIsbn().trim().isEmpty() ? null : book.getIsbn());
        existingBook.setDescription(book.getDescription());
        existingBook.setPublisher(book.getPublisher());
        existingBook.setPublishYear(book.getPublishYear());
        existingBook.setQuantity(book.getQuantity());
        
        // Load category từ database nếu có category ID
        if (book.getCategory() != null && book.getCategory().getId() != null) {
            var category = categoryRepository.findById(book.getCategory().getId()).orElse(null);
            existingBook.setCategory(category);
        }
        
        bookRepository.save(existingBook);
    }

    public boolean isInStock(Long bookId, int quantity) {
        return bookRepository.findById(bookId)
                .map(book -> book.getQuantity() >= quantity)
                .orElse(false);
    }

    public void reduceStock(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Sách không tìm thấy"));
        if (book.getQuantity() < quantity) {
            throw new IllegalStateException("Sách '" + book.getTitle() + "' chỉ còn " + book.getQuantity() + " cuốn");
        }
        book.setQuantity(book.getQuantity() - quantity);
        bookRepository.save(book);
    }

    public void deleteBookById(Long id) {
        bookRepository.deleteById(id);
    }

    public List<Book> searchBooks(String keyword, Integer pageNo, Integer pageSize, String sortBy) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                keyword, keyword, PageRequest.of(pageNo, pageSize, Sort.by(sortBy))
        ).getContent();
    }
}
