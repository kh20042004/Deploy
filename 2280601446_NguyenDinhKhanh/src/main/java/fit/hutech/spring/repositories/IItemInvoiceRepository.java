package fit.hutech.spring.repositories;

import fit.hutech.spring.entities.ItemInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IItemInvoiceRepository extends JpaRepository<ItemInvoice, Long> {
    @Query("SELECT COUNT(ii) > 0 FROM ItemInvoice ii WHERE ii.invoice.user.id = :userId AND ii.book.id = :bookId")
    boolean existsByUserIdAndBookId(@Param("userId") Long userId, @Param("bookId") Long bookId);
}
