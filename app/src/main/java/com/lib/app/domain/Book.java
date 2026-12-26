package com.university.library.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 220)
    private String subtitle;

    @Column(nullable = false, length = 240)
    private String author;

    @Column(nullable = false, unique = true, length = 32)
    private String isbn;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(length = 80)
    private String edition;

    @Column(length = 120)
    private String publisher;

    @Column(name = "publication_year")
    private Integer publicationYear;

    @Column(length = 160)
    private String foreword;

    @Column(name = "call_number", length = 40)
    private String callNumber;

    @Column(name = "cover_accent", length = 20)
    private String coverAccent;

    @Column(name = "pickup_location", nullable = false, length = 100)
    private String pickupLocation = "Main Library";

    @Column(name = "loan_period_days", nullable = false)
    private Integer loanPeriodDays = 14;

    @Column(length = 1500)
    private String description;

    @Column(name = "pull_quote", length = 400)
    private String pullQuote;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookCopy> copies = new ArrayList<>();

    public Book() {}

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getEdition() { return edition; }
    public void setEdition(String edition) { this.edition = edition; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public Integer getPublicationYear() { return publicationYear; }
    public void setPublicationYear(Integer publicationYear) { this.publicationYear = publicationYear; }
    public String getForeword() { return foreword; }
    public void setForeword(String foreword) { this.foreword = foreword; }
    public String getCallNumber() { return callNumber; }
    public void setCallNumber(String callNumber) { this.callNumber = callNumber; }
    public String getCoverAccent() { return coverAccent; }
    public void setCoverAccent(String coverAccent) { this.coverAccent = coverAccent; }
    public String getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
    public Integer getLoanPeriodDays() { return loanPeriodDays; }
    public void setLoanPeriodDays(Integer loanPeriodDays) { this.loanPeriodDays = loanPeriodDays; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPullQuote() { return pullQuote; }
    public void setPullQuote(String pullQuote) { this.pullQuote = pullQuote; }
    public Instant getCreatedAt() { return createdAt; }
    public List<BookCopy> getCopies() { return copies; }
}
