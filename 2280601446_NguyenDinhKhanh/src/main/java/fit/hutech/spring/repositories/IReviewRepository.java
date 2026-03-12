package fit.hutech.spring.repositories;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.Review;
import fit.hutech.spring.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByBookOrderByCreatedAtDesc(Book book);

    Optional<Review> findByUserAndBook(User user, Book book);

    boolean existsByUserAndBook(User user, Book book);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.book = ?1")
    Double getAverageRatingByBook(Book book);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.book = ?1")
    Long countByBook(Book book);
}
