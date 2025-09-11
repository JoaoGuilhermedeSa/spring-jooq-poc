INSERT INTO author (id, first_name, last_name) VALUES (1, 'John', 'Doe');
INSERT INTO author (id, first_name, last_name) VALUES (2, 'Jane', 'Doe');

INSERT INTO book (id, title) VALUES (1, 'My First Book');
INSERT INTO book (id, title) VALUES (2, 'My Second Book');
INSERT INTO book (id, title) VALUES (3, 'A Third Book');

INSERT INTO author_book (author_id, book_id) VALUES (1, 1);
INSERT INTO author_book (author_id, book_id) VALUES (1, 2);
INSERT INTO author_book (author_id, book_id) VALUES (2, 3);