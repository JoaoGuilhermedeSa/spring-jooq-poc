package com.example.jooq;

import com.example.jooq.db.tables.pojos.Author;
import com.example.jooq.db.tables.pojos.Book;
import com.example.jooq.db.tables.records.BookRecord;
import org.jooq.DSLContext;
import org.jooq.SelectQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.example.jooq.db.tables.Author.AUTHOR;
import static com.example.jooq.db.tables.AuthorBook.AUTHOR_BOOK;
import static com.example.jooq.db.tables.Book.BOOK;

@RestController
public class BookController {

    @Autowired
    private DSLContext dsl;

    @GetMapping("/books")
    public List<Book> getBooks() {
        return dsl.selectFrom(BOOK).fetchInto(Book.class);
    }

    @GetMapping("/authors/{authorId}/books")
    public List<Book> getBooksByAuthor(@PathVariable int authorId) {
        return dsl.select(BOOK.fields())
                .from(BOOK)
                .join(AUTHOR_BOOK).on(BOOK.ID.eq(AUTHOR_BOOK.BOOK_ID))
                .where(AUTHOR_BOOK.AUTHOR_ID.eq(authorId))
                .fetchInto(Book.class);
    }

    @GetMapping("/books/{bookId}/authors")
    public List<Author> getAuthorsByBook(@PathVariable int bookId) {
        return dsl.select(AUTHOR.fields())
                .from(AUTHOR)
                .join(AUTHOR_BOOK).on(AUTHOR.ID.eq(AUTHOR_BOOK.AUTHOR_ID))
                .where(AUTHOR_BOOK.BOOK_ID.eq(bookId))
                .fetchInto(Author.class);
    }

    @GetMapping("/books/search")
    public List<Book> searchBooks(@RequestParam(required = false) String title) {
        SelectQuery<BookRecord> query = dsl.selectQuery(BOOK);
        if (title != null) {
            query.addConditions(BOOK.TITLE.likeIgnoreCase("%" + title + "%"));
        }
        return query.fetchInto(Book.class);
    }
}
