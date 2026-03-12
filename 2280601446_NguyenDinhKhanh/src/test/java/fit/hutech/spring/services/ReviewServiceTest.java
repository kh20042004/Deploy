package fit.hutech.spring.services;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.Review;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.repositories.IReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReviewService Unit Tests")
class ReviewServiceTest {

    @Mock
    private IReviewRepository reviewRepository;

    @InjectMocks
    private ReviewService reviewService;

    private User testUser;
    private Book testBook;
    private Review testReview;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).username("testuser").build();
        testBook = Book.builder().id(1L).title("Test Book").author("Author").price(100.0).build();
        testReview = Review.builder()
                .id(1L)
                .rating(5)
                .comment("Great book!")
                .user(testUser)
                .book(testBook)
                .build();
    }

    @Test
    @DisplayName("getReviewsByBook - trả về danh sách review")
    void getReviewsByBook_shouldReturnReviews() {
        List<Review> reviews = Arrays.asList(testReview);
        when(reviewRepository.findByBookOrderByCreatedAtDesc(testBook)).thenReturn(reviews);

        List<Review> result = reviewService.getReviewsByBook(testBook);

        assertEquals(1, result.size());
        assertEquals(testReview, result.get(0));
        verify(reviewRepository).findByBookOrderByCreatedAtDesc(testBook);
    }

    @Test
    @DisplayName("getUserReview - trả về review nếu tồn tại")
    void getUserReview_shouldReturnReview() {
        when(reviewRepository.findByUserAndBook(testUser, testBook))
                .thenReturn(Optional.of(testReview));

        Optional<Review> result = reviewService.getUserReview(testUser, testBook);

        assertTrue(result.isPresent());
        assertEquals(5, result.get().getRating());
    }

    @Test
    @DisplayName("getUserReview - trả về empty nếu chưa review")
    void getUserReview_shouldReturnEmpty() {
        when(reviewRepository.findByUserAndBook(testUser, testBook))
                .thenReturn(Optional.empty());

        Optional<Review> result = reviewService.getUserReview(testUser, testBook);

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("hasUserReviewed - trả về true khi đã review")
    void hasUserReviewed_shouldReturnTrue() {
        when(reviewRepository.existsByUserAndBook(testUser, testBook)).thenReturn(true);

        assertTrue(reviewService.hasUserReviewed(testUser, testBook));
    }

    @Test
    @DisplayName("hasUserReviewed - trả về false khi chưa review")
    void hasUserReviewed_shouldReturnFalse() {
        when(reviewRepository.existsByUserAndBook(testUser, testBook)).thenReturn(false);

        assertFalse(reviewService.hasUserReviewed(testUser, testBook));
    }

    @Test
    @DisplayName("getAverageRating - tính trung bình và làm tròn")
    void getAverageRating_shouldCalculateAverage() {
        when(reviewRepository.getAverageRatingByBook(testBook)).thenReturn(4.333333);

        Double avg = reviewService.getAverageRating(testBook);

        assertEquals(4.3, avg);
    }

    @Test
    @DisplayName("getAverageRating - trả về 0 khi chưa có review")
    void getAverageRating_shouldReturnZeroWhenNoReviews() {
        when(reviewRepository.getAverageRatingByBook(testBook)).thenReturn(null);

        Double avg = reviewService.getAverageRating(testBook);

        assertEquals(0.0, avg);
    }

    @Test
    @DisplayName("getReviewCount - trả về số lượng review")
    void getReviewCount_shouldReturnCount() {
        when(reviewRepository.countByBook(testBook)).thenReturn(5L);

        assertEquals(5L, reviewService.getReviewCount(testBook));
    }

    @Test
    @DisplayName("saveReview - tạo mới khi chưa review")
    void saveReview_shouldCreateNewReview() {
        when(reviewRepository.findByUserAndBook(testUser, testBook))
                .thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);

        Review result = reviewService.saveReview(testReview);

        assertNotNull(result);
        assertEquals(5, result.getRating());
        verify(reviewRepository).save(testReview);
    }

    @Test
    @DisplayName("saveReview - cập nhật khi đã có review")
    void saveReview_shouldUpdateExistingReview() {
        Review existingReview = Review.builder()
                .id(1L).rating(3).comment("Old comment")
                .user(testUser).book(testBook).build();
        Review newReview = Review.builder()
                .rating(5).comment("Updated!")
                .user(testUser).book(testBook).build();

        when(reviewRepository.findByUserAndBook(testUser, testBook))
                .thenReturn(Optional.of(existingReview));
        when(reviewRepository.save(any(Review.class))).thenReturn(existingReview);

        Review result = reviewService.saveReview(newReview);

        assertEquals(5, existingReview.getRating());
        assertEquals("Updated!", existingReview.getComment());
        verify(reviewRepository).save(existingReview);
    }

    @Test
    @DisplayName("deleteReview - xóa review theo id")
    void deleteReview_shouldDeleteById() {
        reviewService.deleteReview(1L);

        verify(reviewRepository).deleteById(1L);
    }
}
