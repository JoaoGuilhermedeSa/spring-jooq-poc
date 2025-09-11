package com.example.jooq;

import com.example.jooq.db.tables.pojos.Author;
import com.example.jooq.dto.AuthorDTO;
import com.example.jooq.dto.AuthorStatsDTO;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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
    public List<AuthorDTO> getAuthors() {
        return dsl.selectFrom(AUTHOR).fetchInto(AuthorDTO.class);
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
                                        .join(AUTHOR_BOOK)
                                        .on(BOOK.ID.eq(AUTHOR_BOOK.BOOK_ID))
                                        .where(AUTHOR_BOOK.AUTHOR_ID.eq(AUTHOR.ID))
                        ).as("books").convertFrom(r -> r.into(com.example.jooq.db.tables.pojos.Book.class))
                )
                .from(AUTHOR)
                .where(AUTHOR.ID.eq(id))
                .fetchOneInto(AuthorDTO.class);
    }

    @GetMapping("/authors/stats")
    public List<AuthorStatsDTO> getAuthorStats() {
        return dsl.select(
                        AUTHOR.FIRST_NAME,
                        AUTHOR.LAST_NAME,
                        count(AUTHOR_BOOK.BOOK_ID).as("bookCount")
                )
                .from(AUTHOR)
                .join(AUTHOR_BOOK).on(AUTHOR.ID.eq(AUTHOR_BOOK.AUTHOR_ID))
                .groupBy(AUTHOR.ID)
                .fetchInto(AuthorStatsDTO.class);
    }

    @PostMapping("/authors")
    public void createAuthors(@RequestBody List<AuthorDTO> authors) {
        dsl.batchInsert(authors.stream().map(authorDTO -> {
            Author author = new Author();
            author.setFirstName(authorDTO.getFirstName());
            author.setLastName(authorDTO.getLastName());
            return dsl.newRecord(AUTHOR, author);
        }).toList()).execute();
    }

    @PutMapping("/authors/{id}")
    public void updateAuthor(@PathVariable int id, @RequestBody AuthorDTO author) {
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