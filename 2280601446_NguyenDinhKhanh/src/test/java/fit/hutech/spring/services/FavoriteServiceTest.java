package fit.hutech.spring.services;

import fit.hutech.spring.entities.Book;
import fit.hutech.spring.entities.Favorite;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.repositories.IFavoriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FavoriteService Unit Tests")
class FavoriteServiceTest {

    @Mock
    private IFavoriteRepository favoriteRepository;

    @InjectMocks
    private FavoriteService favoriteService;

    private User testUser;
    private Book testBook;
    private Favorite testFavorite;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).username("testuser").build();
        testBook = Book.builder().id(1L).title("Test Book").author("Author").price(100.0).build();
        testFavorite = Favorite.builder()
                .id(1L)
                .user(testUser)
                .book(testBook)
                .build();
    }

    @Test
    @DisplayName("getUserFavorites - trả về danh sách yêu thích")
    void getUserFavorites_shouldReturnFavorites() {
        List<Favorite> favorites = Arrays.asList(testFavorite);
        when(favoriteRepository.findByUserOrderByCreatedAtDesc(testUser)).thenReturn(favorites);

        List<Favorite> result = favoriteService.getUserFavorites(testUser);

        assertEquals(1, result.size());
        assertEquals(testFavorite, result.get(0));
        verify(favoriteRepository).findByUserOrderByCreatedAtDesc(testUser);
    }

    @Test
    @DisplayName("isFavorited - trả về true khi đã yêu thích")
    void isFavorited_shouldReturnTrue() {
        when(favoriteRepository.existsByUserAndBook(testUser, testBook)).thenReturn(true);

        assertTrue(favoriteService.isFavorited(testUser, testBook));
    }

    @Test
    @DisplayName("isFavorited - trả về false khi chưa yêu thích")
    void isFavorited_shouldReturnFalse() {
        when(favoriteRepository.existsByUserAndBook(testUser, testBook)).thenReturn(false);

        assertFalse(favoriteService.isFavorited(testUser, testBook));
    }

    @Test
    @DisplayName("toggleFavorite - thêm yêu thích khi chưa có")
    void toggleFavorite_shouldAddWhenNotFavorited() {
        when(favoriteRepository.existsByUserAndBook(testUser, testBook)).thenReturn(false);

        favoriteService.toggleFavorite(testUser, testBook);

        verify(favoriteRepository).save(any(Favorite.class));
        verify(favoriteRepository, never()).deleteByUserAndBook(any(), any());
    }

    @Test
    @DisplayName("toggleFavorite - xóa yêu thích khi đã có")
    void toggleFavorite_shouldRemoveWhenAlreadyFavorited() {
        when(favoriteRepository.existsByUserAndBook(testUser, testBook)).thenReturn(true);

        favoriteService.toggleFavorite(testUser, testBook);

        verify(favoriteRepository).deleteByUserAndBook(testUser, testBook);
        verify(favoriteRepository, never()).save(any(Favorite.class));
    }

    @Test
    @DisplayName("getFavoriteCount - trả về số lượng yêu thích")
    void getFavoriteCount_shouldReturnCount() {
        when(favoriteRepository.countByBook(testBook)).thenReturn(10L);

        assertEquals(10L, favoriteService.getFavoriteCount(testBook));
    }
}
