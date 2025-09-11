package com.example.jooq;

import com.example.jooq.db.tables.pojos.Author;
import com.example.jooq.dto.AuthorDTO;
import org.jooq.DSLContext;
import org.jooq.Record3;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

import java.util.List;

import static com.example.jooq.db.tables.Author.AUTHOR;
import static com.example.jooq.db.tables.AuthorBook.AUTHOR_BOOK;
import static com.example.jooq.db.tables.Book.BOOK;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

@RestController
public class AuthorController {

    @Autowired
    private DSLContext dsl;

    @GetMapping("/authors")
    public List<Author> getAuthors() {
        return dsl.selectFrom(AUTHOR).fetchInto(Author.class);
    }

    @GetMapping("/authors/{id}")
    public AuthorDTO getAuthor(@PathVariable int id) {
        return dsl.select(
                        AUTHOR.ID,
                        AUTHOR.FIRST_NAME,
                        AUTHOR.LAST_NAME,
                        multiset(
                                select(BOOK.ID, BOOK.TITLE)
                                        .from(BOOK)
                                        .join(com.example.jooq.db.tables.AuthorBook.AUTHOR_BOOK)
                                        .on(BOOK.ID.eq(com.example.jooq.db.tables.AuthorBook.AUTHOR_BOOK.BOOK_ID))
                                        .where(com.example.jooq.db.tables.AuthorBook.AUTHOR_BOOK.AUTHOR_ID.eq(AUTHOR.ID))
                        ).as("books").convertFrom(r -> r.into(com.example.jooq.db.tables.pojos.Book.class))
                )
                .from(AUTHOR)
                .where(AUTHOR.ID.eq(id))
                .fetchOneInto(AuthorDTO.class);
    }

    @GetMapping("/authors/stats")
    public List<Record3<String, String, Integer>> getAuthorStats() {
        return dsl.select(
                        AUTHOR.FIRST_NAME,
                        AUTHOR.LAST_NAME,
                        count(AUTHOR_BOOK.BOOK_ID).as("book_count")
                )
                .from(AUTHOR)
                .join(AUTHOR_BOOK).on(AUTHOR.ID.eq(AUTHOR_BOOK.AUTHOR_ID))
                .groupBy(AUTHOR.ID)
                .fetch();
    }

    @PostMapping("/authors")
    public void createAuthors(@RequestBody List<Author> authors) {
        dsl.batchInsert(authors.stream().map(author -> dsl.newRecord(AUTHOR, author)).collect(Collectors.toList())).execute();
    }

    @PutMapping("/authors/{id}")
    public void updateAuthor(@PathVariable int id, @RequestBody Author author) {
        dsl.update(AUTHOR)
                .set(AUTHOR.FIRST_NAME, author.getFirstName())
                .set(AUTHOR.LAST_NAME, author.getLastName())
                .where(AUTHOR.ID.eq(id))
                .execute();
    }

    @DeleteMapping("/authors/{id}")
    public void deleteAuthor(@PathVariable int id) {
        dsl.transaction(configuration -> {
            dsl.deleteFrom(AUTHOR_BOOK)
                    .where(AUTHOR_BOOK.AUTHOR_ID.eq(id))
                    .execute();
            dsl.deleteFrom(AUTHOR)
                    .where(AUTHOR.ID.eq(id))
                    .execute();
        });
    }
}