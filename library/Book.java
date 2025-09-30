package mariadb.library;

import lombok.Data;

@Data
public class Book {
    private String bookId;
    private String title;
    private String author;
    private String publisher;
    private int price;
    private int pubYear;
}
