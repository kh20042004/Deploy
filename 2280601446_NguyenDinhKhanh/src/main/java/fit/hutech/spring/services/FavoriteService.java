package fit.hutech.spring.services;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.Favorite;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.repositories.IFavoriteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = {Exception.class, Throwable.class})
public class FavoriteService {

    private final IFavoriteRepository favoriteRepository;

    public List<Favorite> getUserFavorites(User user) {
        return favoriteRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public boolean isFavorited(User user, Book book) {
        return favoriteRepository.existsByUserAndBook(user, book);
    }

    public void toggleFavorite(User user, Book book) {
        if (favoriteRepository.existsByUserAndBook(user, book)) {
            favoriteRepository.deleteByUserAndBook(user, book);
            log.info("Favorite removed: user={}, book={}", user.getUsername(), book.getTitle());
        } else {
            Favorite favorite = Favorite.builder()
                    .user(user)
                    .book(book)
                    .build();
            favoriteRepository.save(favorite);
            log.info("Favorite added: user={}, book={}", user.getUsername(), book.getTitle());
        }
    }

    public Long getFavoriteCount(Book book) {
        return favoriteRepository.countByBook(book);
    }
}
