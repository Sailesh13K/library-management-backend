package com.library.management.repository;

import com.library.management.entity.BookCopy;
import com.library.management.entity.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    List<BookCopy> findByStatus(CopyStatus status);
}
