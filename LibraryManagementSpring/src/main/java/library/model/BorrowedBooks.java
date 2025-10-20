package library.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "borrowedbooks")
public class BorrowedBooks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne
    @JoinColumn(name = "userid",nullable = false)
    private Users users;
    @ManyToOne
    @JoinColumn(name="bookid",nullable = false)
    private Books books;

    @Column(name="issuedate")
    private Date issueDate;
    @Column(name="returndate")
    private Date returnDate;
}
