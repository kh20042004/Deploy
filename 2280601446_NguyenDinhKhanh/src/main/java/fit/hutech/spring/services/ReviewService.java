package fit.hutech.spring.services;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.Review;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.repositories.IItemInvoiceRepository;
import fit.hutech.spring.repositories.IReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = {Exception.class, Throwable.class})
public class ReviewService {

    private final IReviewRepository reviewRepository;
    private final IItemInvoiceRepository itemInvoiceRepository;

    public List<Review> getReviewsByBook(Book book) {
        return reviewRepository.findByBookOrderByCreatedAtDesc(book);
    }

    public Optional<Review> getUserReview(User user, Book book) {
        return reviewRepository.findByUserAndBook(user, book);
    }

    public boolean hasUserReviewed(User user, Book book) {
        return reviewRepository.existsByUserAndBook(user, book);
    }

    public Double getAverageRating(Book book) {
        Double avg = reviewRepository.getAverageRatingByBook(book);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    public Long getReviewCount(Book book) {
        return reviewRepository.countByBook(book);
    }

    public boolean hasUserPurchased(User user, Book book) {
        return itemInvoiceRepository.existsByUserIdAndBookId(user.getId(), book.getId());
    }

    public Review saveReview(Review review) {
        // Kiểm tra user đã review chưa -> update thay vì tạo mới
        Optional<Review> existing = reviewRepository.findByUserAndBook(review.getUser(), review.getBook());
        if (existing.isPresent()) {
            Review existingReview = existing.get();
            existingReview.setRating(review.getRating());
            existingReview.setComment(review.getComment());
            log.info("Review updated: user={}, book={}, rating={}", 
                review.getUser().getUsername(), review.getBook().getTitle(), review.getRating());
            return reviewRepository.save(existingReview);
        }
        log.info("Review created: user={}, book={}, rating={}", 
            review.getUser().getUsername(), review.getBook().getTitle(), review.getRating());
        return reviewRepository.save(review);
    }

    public void deleteReview(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }
}
