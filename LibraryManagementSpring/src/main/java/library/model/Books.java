package library.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Books {

    @Id
    private int id;
    private String title;
    private String isbn;
    private String genre;
    @ManyToOne
    @JoinColumn(name="author_id")
    private Authors authors;

    @OneToMany(mappedBy = "books",cascade = CascadeType.ALL)
    private List<BorrowedBooks> borrowedBooks;

}
