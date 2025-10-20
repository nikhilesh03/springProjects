package library.service;

import library.dto.BorrowedBookRequest;
import library.model.Books;
import library.model.BorrowedBooks;
import library.model.Users;
import library.repository.BookRepository;
import library.repository.BorrowedBookRepository;
import library.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class BookService {

    private final BookRepository bookRepository;

    private final UserRepository userRepository;

    private final BorrowedBookRepository borrowedBookRepository;

    @Autowired
    public BookService(BookRepository bookRepository, UserRepository userRepository, BorrowedBookRepository borrowedBookRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.borrowedBookRepository = borrowedBookRepository;
    }

    public List<Books> listBooks() {
        return bookRepository.findAll();
    }

    public record ValidatedEntities(Users users, Books books) {
    }

    private Optional<ValidatedEntities> validateEntities(BorrowedBookRequest borrowedBookRequest) {
        Optional<Users> userOpt = userRepository.findByEmail(borrowedBookRequest.getUserEmail());
        if (userOpt.isEmpty()) {
            log.error("User '{}' is not registered yet", borrowedBookRequest.getUserEmail());
            return Optional.empty();
        }

        Optional<Books> bookOpt = bookRepository.findById(borrowedBookRequest.getBookId());
        if (bookOpt.isEmpty()) {
            log.error("Book with ID {} is not in the catalogue", borrowedBookRequest.getBookId());
            return Optional.empty();
        }

        return Optional.of(new ValidatedEntities(userOpt.get(), bookOpt.get()));
    }

    public void borrowBooks(BorrowedBookRequest borrowedBookRequest) {
        Optional<ValidatedEntities> validatedEntities = validateEntities(borrowedBookRequest);

        if (validatedEntities.isEmpty()) return;

        Users user = validatedEntities.get().users();
        Books books = validatedEntities.get().books();

        Optional<BorrowedBooks> checkBorrow = borrowedBookRepository.findByUsersAndBooksAndReturnDateIsNull(user, books);
        if (checkBorrow.isPresent()) {
            log.warn("User {} already borrowed the book {} ", user.getName(), books.getTitle());
            return;
        }
        try {
            BorrowedBooks borrowedBooks = new BorrowedBooks();
            borrowedBooks.setUsers(user);
            borrowedBooks.setBooks(books);
            borrowedBooks.setIssueDate(new Date());
            borrowedBookRepository.save(borrowedBooks);
        } catch (Exception e) {
            log.error("borrowBooks Failed with exception ", e);
            throw new RuntimeException(e);
        }

        log.info("Book '{}' borrowed by '{}'", books.getTitle(), user.getName());
    }

    public void returnBooks(BorrowedBookRequest borrowedBookRequest) {
        Optional<ValidatedEntities> validated = validateEntities(borrowedBookRequest);
        if (validated.isEmpty()) return;

        Users user = validated.get().users();
        Books book = validated.get().books();

        Optional<BorrowedBooks> activeBorrow =
                borrowedBookRepository.findByUsersAndBooksAndReturnDateIsNull(user, book);

        if (activeBorrow.isEmpty()) {
            log.warn("User '{}' has not borrowed the book '{}' to return it", user.getName(), book.getTitle());
            return;
        }

        try {
            BorrowedBooks borrowedBooks = activeBorrow.get();
            borrowedBooks.setReturnDate(new Date());
            borrowedBookRepository.save(borrowedBooks);

            log.info("Book '{}' returned by '{}'", book.getTitle(), user.getName());
        } catch (Exception e) {
            log.error("returnBooks failed with exception", e);
            throw new RuntimeException(e);
        }
    }
}
