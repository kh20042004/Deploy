package fit.hutech.spring.services;

import fit.hutech.spring.daos.Cart;
import fit.hutech.spring.daos.Item;
import fit.hutech.spring.entities.Invoice;
import fit.hutech.spring.entities.ItemInvoice;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.repositories.IBookRepository;
import fit.hutech.spring.repositories.IInvoiceRepository;
import fit.hutech.spring.repositories.IItemInvoiceRepository;
import fit.hutech.spring.services.BookService;
import javax.servlet.http.HttpSession;
import javax.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {
    private static final String CART_SESSION_KEY = "cart";
    
    private final IInvoiceRepository invoiceRepository;
    private final IItemInvoiceRepository itemInvoiceRepository;
    private final IBookRepository bookRepository;
    private final BookService bookService;

    public Cart getCart(@NotNull HttpSession session) {
        return Optional.ofNullable((Cart) session.getAttribute(CART_SESSION_KEY))
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    session.setAttribute(CART_SESSION_KEY, cart);
                    return cart;
                });
    }

    public void updateCart(@NotNull HttpSession session, Cart cart) {
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeCart(@NotNull HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public int getSumQuantity(@NotNull HttpSession session) {
        return getCart(session).getCartItems().stream()
                .mapToInt(Item::getQuantity)
                .sum();
    }

    public double getSumPrice(@NotNull HttpSession session) {
        return getCart(session).getCartItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    @Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = {Exception.class, Throwable.class})
    public Invoice saveCart(@NotNull HttpSession session, @NotNull User user) {
        var cart = getCart(session);
        if (cart.getCartItems().isEmpty()) return null;

        // Kiểm tra tồn kho trước khi thanh toán
        for (Item item : cart.getCartItems()) {
            if (!bookService.isInStock(item.getBookId(), item.getQuantity())) {
                var book = bookRepository.findById(item.getBookId()).orElse(null);
                String bookName = book != null ? book.getTitle() : "Sách";
                int available = book != null ? book.getQuantity() : 0;
                throw new IllegalStateException(
                    "Sách '" + bookName + "' chỉ còn " + available + " cuốn trong kho");
            }
        }

        var invoice = new Invoice();
        invoice.setInvoiceDate(new Date());
        invoice.setPrice(getSumPrice(session));
        invoice.setUser(user);
        invoiceRepository.save(invoice);

        cart.getCartItems().forEach(item -> {
            var items = new ItemInvoice();
            items.setInvoice(invoice);
            items.setQuantity(item.getQuantity());
            items.setBook(bookRepository.findById(item.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("Sách không tìm thấy")));
            itemInvoiceRepository.save(items);
            
            // Giảm số lượng tồn kho
            bookService.reduceStock(item.getBookId(), item.getQuantity());
        });

        removeCart(session);
        return invoice;
    }
}
