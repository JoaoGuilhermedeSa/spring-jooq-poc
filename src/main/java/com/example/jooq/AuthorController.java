package com.example.jooq;

import com.example.jooq.db.tables.pojos.Author;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.example.jooq.db.tables.Author.AUTHOR;

@RestController
public class AuthorController {

    @Autowired
    private DSLContext dsl;

    @GetMapping("/authors")
    public List<Author> getAuthors() {
        return dsl.selectFrom(AUTHOR).fetchInto(Author.class);
    }
}
