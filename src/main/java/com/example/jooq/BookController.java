package com.example.jooq;

import com.example.jooq.dto.AuthorDTO;
import com.example.jooq.dto.BookDTO;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.SelectQuery;
import org.jooq.impl.DSL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static com.example.jooq.db.tables.Author.AUTHOR;
import static com.example.jooq.db.tables.AuthorBook.AUTHOR_BOOK;
import static com.example.jooq.db.tables.Book.BOOK;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

@RestController
public class BookController {

    @Autowired
    private DSLContext dsl;

    @GetMapping("/books")
    public List<BookDTO> getBooks() {
        return dsl.select(
                        BOOK.ID,
                        BOOK.TITLE,
                        multiset(
                                select(AUTHOR.ID, AUTHOR.FIRST_NAME, AUTHOR.LAST_NAME)
                                        .from(AUTHOR)
                                        .join(AUTHOR_BOOK).on(AUTHOR.ID.eq(AUTHOR_BOOK.AUTHOR_ID))
                                        .where(AUTHOR_BOOK.BOOK_ID.eq(BOOK.ID))
                        ).as("authors").convertFrom(r -> r.into(AuthorDTO.class))
                )
                .from(BOOK)
                .fetchInto(BookDTO.class);
    }

    @GetMapping("/authors/{authorId}/books")
    public List<BookDTO> getBooksByAuthor(@PathVariable int authorId) {
        return dsl.select(BOOK.fields())
                .from(BOOK)
                .join(AUTHOR_BOOK).on(BOOK.ID.eq(AUTHOR_BOOK.BOOK_ID))
                .where(AUTHOR_BOOK.AUTHOR_ID.eq(authorId))
                .fetchInto(BookDTO.class);
    }

    @GetMapping("/books/{bookId}/authors")
    public List<AuthorDTO> getAuthorsByBook(@PathVariable int bookId) {
        return dsl.select(AUTHOR.fields())
                .from(AUTHOR)
                .join(AUTHOR_BOOK).on(AUTHOR.ID.eq(AUTHOR_BOOK.AUTHOR_ID))
                .where(AUTHOR_BOOK.BOOK_ID.eq(bookId))
                .fetchInto(AuthorDTO.class);
    }

    @GetMapping("/books/search")
    public List<BookDTO> searchBooks(@RequestParam(required = false) String title) {
        SelectQuery query = dsl.selectQuery();
        query.addFrom(BOOK);
        if (title != null) {
            query.addConditions(BOOK.TITLE.likeIgnoreCase("%" + title + "%"));
        }
        return query.fetchInto(BookDTO.class);
    }
}
