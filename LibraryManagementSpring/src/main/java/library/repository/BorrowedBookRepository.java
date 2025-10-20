package library.repository;

import library.model.Books;
import library.model.BorrowedBooks;
import library.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BorrowedBookRepository extends JpaRepository<BorrowedBooks, Integer> {
    Optional<BorrowedBooks> findByUsersAndBooksAndReturnDateIsNull(Users user, Books books);
}
