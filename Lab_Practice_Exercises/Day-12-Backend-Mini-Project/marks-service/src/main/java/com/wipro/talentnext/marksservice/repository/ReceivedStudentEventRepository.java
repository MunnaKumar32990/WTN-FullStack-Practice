package com.wipro.talentnext.marksservice.repository;

import com.wipro.talentnext.marksservice.model.ReceivedStudentEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReceivedStudentEventRepository
        extends JpaRepository<ReceivedStudentEvent, Long> {

    boolean existsByStudentId(Long studentId);

    List<ReceivedStudentEvent> findAllByOrderByReceivedAtAsc();
}
