package com.university.library.domain;

import com.university.library.domain.enums.CopyCondition;
import com.university.library.domain.enums.CopyStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "book_copies")
public class BookCopy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false, unique = true, length = 60)
    private String barcode;

    @Enumerated(EnumType.STRING)
    @Column(name = "copy_status", nullable = false, length = 20)
    private CopyStatus status = CopyStatus.ON_SHELF;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_condition", nullable = false, length = 20)
    private CopyCondition condition = CopyCondition.GOOD;

    @Column(name = "shelf_location", length = 80)
    private String shelfLocation = "Main Library - Stacks A";

    public BookCopy() {}

    public BookCopy(Book book, String barcode, CopyStatus status, CopyCondition condition, String shelfLocation) {
        this.book = book;
        this.barcode = barcode;
        this.status = status;
        this.condition = condition;
        this.shelfLocation = shelfLocation;
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public CopyStatus getStatus() { return status; }
    public void setStatus(CopyStatus status) { this.status = status; }
    public CopyCondition getCondition() { return condition; }
    public void setCondition(CopyCondition condition) { this.condition = condition; }
    public String getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }
}
