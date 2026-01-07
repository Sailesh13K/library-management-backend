package com.library.management.service;

import com.library.management.dto.ReturnBookResponse;
import com.library.management.entity.BookCopy;
import com.library.management.entity.CopyStatus;
import com.library.management.entity.IssueRecord;
import com.library.management.entity.User;
import com.library.management.exception.InvalidOperationException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.repository.BookCopyRepository;
import com.library.management.repository.IssueRecordRepository;
import com.library.management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class IssueService {

    private final BookCopyRepository bookCopyRepository;
    private final UserRepository userRepository;
    private final IssueRecordRepository issueRecordRepository;
    private final AuditService auditService;


    private static final int DUE_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0;

    public IssueService(BookCopyRepository bookCopyRepository,
                        UserRepository userRepository,
                        IssueRecordRepository issueRecordRepository, AuditService auditService) {
        this.bookCopyRepository = bookCopyRepository;
        this.userRepository = userRepository;
        this.issueRecordRepository = issueRecordRepository;
        this.auditService = auditService;
    }

    // ISSUE BOOK
    @Transactional
    public String issueBook(Long copyId, String userEmail) {

        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new ResourceNotFoundException("Book copy not found"));

        if (copy.getStatus() != CopyStatus.AVAILABLE) {
            throw new InvalidOperationException("Book copy is not available");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        IssueRecord record = IssueRecord.builder()
                .user(user)
                .bookCopy(copy)
                .issueDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(DUE_DAYS))
                .fineAmount(0)
                .build();

        copy.setStatus(CopyStatus.ISSUED);

        bookCopyRepository.save(copy);
        issueRecordRepository.save(record);
        auditService.log(
                userEmail,
                "BOOK_ISSUED",
                "Issued copy ID " + copyId
        );

        return "Book issued successfully. Due date: " + record.getDueDate();
    }

    // RETURN BOOK
    @Transactional
    public ReturnBookResponse returnBook(Long copyId) {

        IssueRecord record = issueRecordRepository
                .findByBookCopyIdAndReturnDateIsNull(copyId)
                .orElseThrow(() -> new RuntimeException("No active issue found"));

        LocalDate returnDate = LocalDate.now();
        record.setReturnDate(returnDate);

        if (returnDate.isAfter(record.getDueDate())) {
            long overdueDays =
                    ChronoUnit.DAYS.between(record.getDueDate(), returnDate);
            record.setFineAmount(overdueDays * FINE_PER_DAY);
        } else {
            record.setFineAmount(0);
        }

        // make book AVAILABLE again
        BookCopy copy = record.getBookCopy();
        copy.setStatus(CopyStatus.AVAILABLE);
        bookCopyRepository.save(copy);

        IssueRecord savedRecord = issueRecordRepository.save(record);

        auditService.log(
                record.getUser().getEmail(),
                "BOOK_RETURNED",
                "Returned copy ID " + copyId + ", Fine: ₹" + record.getFineAmount()
        );

        ReturnBookResponse response = new ReturnBookResponse();
        response.setCopyId(copyId)
                    .setBookTitle(copy.getBook().getTitle())
                    .setIssueDate(savedRecord.getIssueDate())
                    .setDueDate(savedRecord.getDueDate())
                    .setReturnDate(savedRecord.getReturnDate())
                    .setFineAmount(savedRecord.getFineAmount());

        return response;
    }


}
