package com.example.jooq.dto;

public class AuthorStatsDTO {
    private String firstName;
    private String lastName;
    private int bookCount;

    public AuthorStatsDTO(String firstName, String lastName, int bookCount) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.bookCount = bookCount;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getBookCount() {
        return bookCount;
    }

    public void setBookCount(int bookCount) {
        this.bookCount = bookCount;
    }
}
