package com.library.management.controller;

import com.library.management.dto.ReturnBookResponse;
import com.library.management.service.IssueService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/issue")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    // LIBRARIAN / ADMIN
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    @PostMapping("/book/{copyId}")
    public String issueBook(@PathVariable Long copyId, Authentication authentication) {

        String userEmail = authentication.getName();
        return issueService.issueBook(copyId, userEmail);
    }

    // LIBRARIAN / ADMIN
    @PostMapping("/return/{copyId}")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ReturnBookResponse returnBook(@PathVariable Long copyId) {
        return issueService.returnBook(copyId);
    }

}
