package com.library.management.repository;

import com.library.management.entity.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {

    Optional<IssueRecord> findByBookCopyIdAndReturnDateIsNull(Long bookCopyId);
}
