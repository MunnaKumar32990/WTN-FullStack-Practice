package com.wipro.talentnext.marksservice.service;

import com.wipro.talentnext.marksservice.exception.MarksNotFoundException;
import com.wipro.talentnext.marksservice.model.Marks;
import com.wipro.talentnext.marksservice.model.ReceivedStudentEvent;
import com.wipro.talentnext.marksservice.repository.MarksRepository;
import com.wipro.talentnext.marksservice.repository.ReceivedStudentEventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarksService {

    private final MarksRepository marksRepository;
    private final ReceivedStudentEventRepository receivedEventRepository;

    public MarksService(MarksRepository marksRepository,
                        ReceivedStudentEventRepository receivedEventRepository) {
        this.marksRepository = marksRepository;
        this.receivedEventRepository = receivedEventRepository;
    }

    public List<Marks> getAllMarks() {
        return marksRepository.findAll();
    }

    public Marks getMarksById(Long marksId) {
        return marksRepository.findById(marksId)
                .orElseThrow(() -> new MarksNotFoundException(marksId));
    }

    public List<Marks> getMarksByStudentId(Long studentId) {
        return marksRepository.findByStudentId(studentId);
    }

    public Marks createMarks(Marks marks) {
        marks.setMarksId(null);
        return marksRepository.save(marks);
    }

    /** Registration events received from Kafka, oldest first. */
    public List<ReceivedStudentEvent> getReceivedStudentEvents() {
        return receivedEventRepository.findAllByOrderByReceivedAtAsc();
    }

    public void deleteMarks(Long marksId) {
        if (!marksRepository.existsById(marksId)) {
            throw new MarksNotFoundException(marksId);
        }
        marksRepository.deleteById(marksId);
    }
}
