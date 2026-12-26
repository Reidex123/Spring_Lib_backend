package com.university.library.config;

import com.university.library.domain.AuditLog;
import com.university.library.domain.Book;
import com.university.library.domain.BookCopy;
import com.university.library.domain.Fine;
import com.university.library.domain.Loan;
import com.university.library.domain.Reservation;
import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.CopyCondition;
import com.university.library.domain.enums.CopyStatus;
import com.university.library.domain.enums.FineStatus;
import com.university.library.domain.enums.LoanStatus;
import com.university.library.domain.enums.ReservationStatus;
import com.university.library.domain.enums.Role;
import com.university.library.repository.AuditLogRepository;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "library.seed.enabled", havingValue = "true", matchIfMissing = false)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final FineRepository fineRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            BookRepository bookRepository,
            BookCopyRepository copyRepository,
            LoanRepository loanRepository,
            ReservationRepository reservationRepository,
            FineRepository fineRepository,
            AuditLogRepository auditLogRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.fineRepository = fineRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = userRepository.save(new User(
                "Samira Khan", "samira.khan@university.edu",
                passwordEncoder.encode("AdminPass!2026"), Role.ADMIN, AccountStatus.ACTIVE));
        User staff = userRepository.save(new User(
                "Elena Martinez", "staff@university.edu",
                passwordEncoder.encode("StaffPass!2026"), Role.STAFF, AccountStatus.ACTIVE));
        User maya = userRepository.save(new User(
                "Maya Patel", "maya.patel@university.edu",
                passwordEncoder.encode("StudentPass!2026"), Role.STUDENT, AccountStatus.ACTIVE));
        User jordan = userRepository.save(new User(
                "Jordan Lee", "jordan.lee@university.edu",
                passwordEncoder.encode("StudentPass!2026"), Role.STUDENT, AccountStatus.ACTIVE));
        User alex = userRepository.save(new User(
                "Alex Morgan", "alex.morgan@university.edu",
                passwordEncoder.encode("StudentPass!2026"), Role.STUDENT, AccountStatus.ACTIVE));
        User daniel = userRepository.save(new User(
                "Daniel Wu", "daniel.wu@university.edu",
                passwordEncoder.encode("StudentPass!2026"), Role.STUDENT, AccountStatus.ACTIVE));
        userRepository.save(new User(
                "Priya Nair", "priya.nair@university.edu",
                passwordEncoder.encode("StudentPass!2026"), Role.STUDENT, AccountStatus.SUSPENDED));

        Book cleanCode = createBook(
                "Clean Code",
                "A Handbook of Agile Software Craftsmanship",
                "Robert C. Martin",
                "978-0132350884",
                "Software Engineering",
                "1st edition",
                "Prentice Hall",
                2008,
                "Foreword by James O. Coplien",
                "QA76.76.D47 M37",
                "#1E4D3B",
                "Clean Code is a handbook of agile software craftsmanship that helps programmers write code that others can read and maintain. Through practical principles, real-world examples, and clear guidance, Robert C. Martin shows how clean code improves maintainability, reduces defects, and makes it easier to extend software over time.",
                "Even bad code can function. But if code isn't clean, it can bring a development organization to its knees."
        );
        BookCopy cc1 = copyRepository.save(new BookCopy(cleanCode, "LIB-CC-001", CopyStatus.ON_SHELF, CopyCondition.GOOD, "Main Library · Floor 2 · A14"));
        BookCopy cc2 = copyRepository.save(new BookCopy(cleanCode, "LIB-CC-002", CopyStatus.ON_LOAN, CopyCondition.GOOD, "Main Library · Floor 2 · A14"));
        copyRepository.save(new BookCopy(cleanCode, "LIB-CC-003", CopyStatus.ON_SHELF, CopyCondition.EXCELLENT, "Main Library · Floor 2 · A14"));
        copyRepository.save(new BookCopy(cleanCode, "LIB-CC-004", CopyStatus.ON_SHELF, CopyCondition.GOOD, "Main Library · Floor 2 · A14"));

        Book clrs = createBook(
                "Introduction to Algorithms",
                "Comprehensive Guide to Modern Algorithm Design",
                "Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest and Clifford Stein",
                "978-0262046305",
                "Algorithms",
                "4th edition",
                "MIT Press",
                2022,
                "Revised university edition",
                "QA76.6 .I5858",
                "#6E2C2E",
                "A rigorous and accessible textbook covering a broad range of algorithms in depth, balancing mathematical rigor with practical engineering insight for undergraduate and graduate computer science study.",
                "Algorithms are the quiet engines beneath every scalable system."
        );
        BookCopy ia1 = copyRepository.save(new BookCopy(clrs, "LIB-IA-001", CopyStatus.ON_LOAN, CopyCondition.GOOD, "Main Library · Floor 3 · B02"));
        BookCopy ia2 = copyRepository.save(new BookCopy(clrs, "LIB-IA-002", CopyStatus.ON_LOAN, CopyCondition.EXCELLENT, "Main Library · Floor 3 · B02"));

        Book os = createBook(
                "Operating System Concepts",
                "Foundations of Processes, Memory, and Storage",
                "Abraham Silberschatz, Peter Baer Galvin and Greg Gagne",
                "978-1119800361",
                "Operating Systems",
                "10th edition",
                "Wiley",
                2018,
                "International student edition",
                "QA76.76.O63 S558",
                "#233A4F",
                "A classic guide to the fundamental concepts and algorithms underlying operating systems, spanning process synchronization, virtual memory, file systems, and kernel security.",
                "An operating system manages complexity so applications can focus on purpose."
        );
        copyRepository.save(new BookCopy(os, "LIB-OS-001", CopyStatus.ON_SHELF, CopyCondition.EXCELLENT, "Main Library · Floor 3 · C08"));
        BookCopy os2 = copyRepository.save(new BookCopy(os, "LIB-OS-002", CopyStatus.ON_LOAN, CopyCondition.GOOD, "Main Library · Floor 3 · C08"));
        copyRepository.save(new BookCopy(os, "LIB-OS-003", CopyStatus.ON_SHELF, CopyCondition.GOOD, "Main Library · Floor 3 · C08"));

        Book db = createBook(
                "Database System Concepts",
                "Relational Models, Transactions, and Query Processing",
                "Abraham Silberschatz, Henry F. Korth and S. Sudarshan",
                "978-0078022159",
                "Computer Science",
                "7th edition",
                "McGraw-Hill",
                2019,
                "Includes SQL and concurrency labs",
                "QA76.9.D3 S56",
                "#6E4B23",
                "Covers the fundamental concepts of database management systems including relational algebra, SQL, indexing, transaction isolation, recovery, and distributed storage.",
                "Good schemas outlive the applications written against them."
        );
        copyRepository.save(new BookCopy(db, "LIB-DB-001", CopyStatus.ON_SHELF, CopyCondition.EXCELLENT, "Main Library · Floor 2 · D04"));
        copyRepository.save(new BookCopy(db, "LIB-DB-002", CopyStatus.ON_SHELF, CopyCondition.GOOD, "Main Library · Floor 2 · D04"));
        copyRepository.save(new BookCopy(db, "LIB-DB-003", CopyStatus.ON_SHELF, CopyCondition.GOOD, "Main Library · Floor 2 · D04"));
        copyRepository.save(new BookCopy(db, "LIB-DB-004", CopyStatus.ON_SHELF, CopyCondition.FAIR, "Main Library · Floor 2 · D04"));

        Book net = createBook(
                "Computer Networking: A Top-Down Approach",
                "Application Protocols to Physical Links",
                "James F. Kurose and Keith W. Ross",
                "978-0136681557",
                "Computer Science",
                "8th edition",
                "Pearson",
                2021,
                "Includes TLS 1.3 & HTTP/3 chapters",
                "TK5105.875.I57 K87",
                "#2A2E33",
                "Introduces networking principles from the application layer down to the physical layer, covering HTTP, TLS security, TCP congestion control, routing, and wireless architectures.",
                "Understanding the wire makes every distributed failure legible."
        );
        BookCopy cn1 = copyRepository.save(new BookCopy(net, "LIB-CN-001", CopyStatus.ON_LOAN, CopyCondition.GOOD, "Main Library · Floor 3 · E11"));
        BookCopy cn2 = copyRepository.save(new BookCopy(net, "LIB-CN-002", CopyStatus.ON_LOAN, CopyCondition.GOOD, "Main Library · Floor 3 · E11"));

        Book compilers = createBook(
                "Compilers: Principles, Techniques, & Tools",
                "Lexical Analysis, Parsing, and Code Optimization",
                "Alfred V. Aho, Monica S. Lam, Ravi Sethi and Jeffrey D. Ullman",
                "978-0321486813",
                "Computer Science",
                "2nd edition",
                "Pearson",
                2006,
                "The Dragon Book edition",
                "QA76.76.C65 A37",
                "#4A2D46",
                "The definitive text on compiler construction, detailing lexical scanners, context-free grammars, type checking, intermediate representations, and register allocation.",
                "Every compiler bridges human intent and machine determinism."
        );
        copyRepository.save(new BookCopy(compilers, "LIB-CP-001", CopyStatus.ON_SHELF, CopyCondition.GOOD, "Main Library · Floor 3 · F01"));
        BookCopy cp2 = copyRepository.save(new BookCopy(compilers, "LIB-CP-002", CopyStatus.ON_LOAN, CopyCondition.FAIR, "Main Library · Floor 3 · F01"));

        Book ddia = createBook(
                "Designing Data-Intensive Applications",
                "The Big Ideas Behind Reliable, Scalable, and Maintainable Systems",
                "Martin Kleppmann",
                "978-1449373320",
                "Software Engineering",
                "1st edition",
                "O'Reilly Media",
                2017,
                "Essential systems engineering reference",
                "QA76.9.D3 K54",
                "#1C4552",
                "A deep architectural survey of storage engines, replication, partitioning, consensus protocols, stream processing, and distributed data guarantees.",
                "Reliability is continuing to work correctly, even when things go wrong."
        );
        copyRepository.save(new BookCopy(ddia, "LIB-DD-001", CopyStatus.ON_SHELF, CopyCondition.EXCELLENT, "Main Library · Floor 2 · A22"));
        copyRepository.save(new BookCopy(ddia, "LIB-DD-002", CopyStatus.ON_SHELF, CopyCondition.EXCELLENT, "Main Library · Floor 2 · A22"));
        BookCopy dd3 = copyRepository.save(new BookCopy(ddia, "LIB-DD-003", CopyStatus.ON_LOAN, CopyCondition.GOOD, "Main Library · Floor 2 · A22"));

        Book csapp = createBook(
                "Computer Systems: A Programmer's Perspective",
                "Architecture, Memory Hierarchy, and Linking",
                "Randal E. Bryant and David R. O'Hallaron",
                "978-0134092669",
                "Operating Systems",
                "3rd edition",
                "Pearson",
                2015,
                "Global edition",
                "QA76.5 .B795",
                "#3B4938",
                "Explains how hardware, compilers, and operating systems interact to execute programs, enabling engineers to write faster, safer, and more predictable systems software.",
                "Abstractions are leaky; the machine beneath always has the final word."
        );
        copyRepository.save(new BookCopy(csapp, "LIB-CS-001", CopyStatus.ON_SHELF, CopyCondition.GOOD, "Main Library · Floor 3 · C15"));
        copyRepository.save(new BookCopy(csapp, "LIB-CS-002", CopyStatus.ON_SHELF, CopyCondition.EXCELLENT, "Main Library · Floor 3 · C15"));

        LocalDate today = LocalDate.now();

        // Maya Patel's loans (shows Active, Overdue, Requested, Returned)
        Loan mayaActiveOs = saveLoan(maya, os, os2, LoanStatus.ACTIVE,
                today.minusDays(4), today, today.minusDays(4), today.plusDays(10), null, 0);
        Loan mayaOverdueAlgo = saveLoan(maya, clrs, ia1, LoanStatus.OVERDUE,
                today.minusDays(18), today.minusDays(14), today.minusDays(18), today.minusDays(4), null, 1);
        saveLoan(maya, db, null, LoanStatus.RETURNED,
                today.minusDays(45), today.minusDays(41), today.minusDays(45), today.minusDays(31), today.minusDays(30), 0);
        // Pickup request (copy assigned when staff confirms pickup so Clean Code stays at 3 ON_SHELF!)
        saveLoan(maya, cleanCode, null, LoanStatus.REQUESTED,
                today.minusDays(1), today.plusDays(3), null, null, null, 0);

        // Staff pickup queue (Jordan Lee & Alex Morgan)
        saveLoan(jordan, os, null, LoanStatus.REQUESTED,
                today.minusDays(2), today.plusDays(2), null, null, null, 0);
        saveLoan(alex, compilers, null, LoanStatus.REQUESTED,
                today.minusDays(3), today.plusDays(1), null, null, null, 0);

        // Other active & due-today loans matching copy ON_LOAN statuses
        saveLoan(daniel, cleanCode, cc2, LoanStatus.ACTIVE,
                today.minusDays(6), today.minusDays(2), today.minusDays(6), today.plusDays(8), null, 0);
        saveLoan(daniel, net, cn1, LoanStatus.ACTIVE,
                today.minusDays(14), today.minusDays(10), today.minusDays(14), today, null, 0);
        saveLoan(alex, clrs, ia2, LoanStatus.ACTIVE,
                today.minusDays(7), today.minusDays(3), today.minusDays(7), today.plusDays(7), null, 0);
        saveLoan(alex, net, cn2, LoanStatus.ACTIVE,
                today.minusDays(3), today.plusDays(1), today.minusDays(3), today.plusDays(11), null, 0);
        saveLoan(jordan, compilers, cp2, LoanStatus.OVERDUE,
                today.minusDays(20), today.minusDays(16), today.minusDays(20), today.minusDays(6), null, 0);
        saveLoan(daniel, ddia, dd3, LoanStatus.ACTIVE,
                today.minusDays(2), today.plusDays(2), today.minusDays(2), today.plusDays(12), null, 0);

        // Reservations matching real DB queue positions
        saveReservation(maya, cleanCode, ReservationStatus.READY_FOR_PICKUP, 1, today.minusDays(3), today.plusDays(4));
        saveReservation(jordan, clrs, ReservationStatus.WAITING, 1, today.minusDays(5), today.plusDays(12));
        saveReservation(maya, clrs, ReservationStatus.WAITING, 2, today.minusDays(2), today.plusDays(15));
        saveReservation(jordan, net, ReservationStatus.WAITING, 1, today.minusDays(4), today.plusDays(10));
        saveReservation(maya, net, ReservationStatus.WAITING, 2, today.minusDays(1), today.plusDays(18));

        // Maya Patel's fines ($12.00 + $8.00 unpaid = $20.00 balance; $3.50 paid)
        saveFine(maya, clrs, mayaOverdueAlgo, "Overdue return", new BigDecimal("12.00"), FineStatus.UNPAID, today.minusDays(3));
        saveFine(maya, os, mayaActiveOs, "Damaged copy fee", new BigDecimal("8.00"), FineStatus.UNPAID, today.minusDays(6));
        Fine paidFine = saveFine(maya, db, null, "Late pickup", new BigDecimal("3.50"), FineStatus.PAID, today.minusDays(28));
        paidFine.setPaidAt(java.time.Instant.now().minusSeconds(86400L * 25));
        fineRepository.save(paidFine);

        // Initial Audit Trail
        auditLogRepository.save(new AuditLog(admin.getEmail(), "SYSTEM_SEED", "catalogue", "SUCCESS",
                "Initialized 8 titles, " + copyRepository.count() + " physical copies, and 7 demo accounts."));
        auditLogRepository.save(new AuditLog(staff.getEmail(), "LOAN_REMINDER", "loan:overdue", "SUCCESS",
                "Queued overdue notice for overdue items."));

        // Reference cc1 to keep copy metadata clear
        log.info("Seeded library database: {} users, {} books, {} copies (sample shelf barcode: {}).",
                userRepository.count(), bookRepository.count(), copyRepository.count(), cc1.getBarcode());
    }

    private Book createBook(
            String title, String subtitle, String author, String isbn, String category,
            String edition, String publisher, int year, String foreword, String callNumber,
            String coverAccent, String description, String pullQuote
    ) {
        Book book = new Book();
        book.setTitle(title);
        book.setSubtitle(subtitle);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setCategory(category);
        book.setEdition(edition);
        book.setPublisher(publisher);
        book.setPublicationYear(year);
        book.setForeword(foreword);
        book.setCallNumber(callNumber);
        book.setCoverAccent(coverAccent);
        book.setPickupLocation("Main Library");
        book.setLoanPeriodDays(14);
        book.setDescription(description);
        book.setPullQuote(pullQuote);
        return bookRepository.save(book);
    }

    private Loan saveLoan(User user, Book book, BookCopy copy, LoanStatus status,
                          LocalDate requested, LocalDate pickupDeadline, LocalDate borrowed,
                          LocalDate due, LocalDate returned, int renewCount) {
        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setCopy(copy);
        loan.setStatus(status);
        loan.setRequestedDate(requested);
        loan.setPickupDeadline(pickupDeadline);
        loan.setBorrowedDate(borrowed);
        loan.setDueDate(due);
        loan.setReturnedDate(returned);
        loan.setRenewCount(renewCount);
        return loanRepository.save(loan);
    }

    private void saveReservation(User user, Book book, ReservationStatus status,
                                 int queuePosition, LocalDate reservedDate, LocalDate expiryDate) {
        Reservation r = new Reservation();
        r.setUser(user);
        r.setBook(book);
        r.setStatus(status);
        r.setQueuePosition(queuePosition);
        r.setReservedDate(reservedDate);
        r.setExpiryDate(expiryDate);
        reservationRepository.save(r);
    }

    private Fine saveFine(User user, Book book, Loan loan, String reason,
                          BigDecimal amount, FineStatus status, LocalDate issuedDate) {
        Fine f = new Fine();
        f.setUser(user);
        f.setBook(book);
        f.setLoan(loan);
        f.setReason(reason);
        f.setAmount(amount);
        f.setStatus(status);
        f.setIssuedDate(issuedDate);
        return fineRepository.save(f);
    }
}
