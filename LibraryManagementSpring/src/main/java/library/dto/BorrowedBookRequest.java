package library.dto;

import lombok.Data;

@Data
public class BorrowedBookRequest {

    private String userEmail;
    private int bookId;
}
