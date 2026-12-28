package com.wipro.talentnext.marksservice.service;

import com.wipro.talentnext.marksservice.exception.MarksNotFoundException;
import com.wipro.talentnext.marksservice.model.Marks;
import com.wipro.talentnext.marksservice.repository.MarksRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarksService {

    private final MarksRepository marksRepository;

    public MarksService(MarksRepository marksRepository) {
        this.marksRepository = marksRepository;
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

    public void deleteMarks(Long marksId) {
        if (!marksRepository.existsById(marksId)) {
            throw new MarksNotFoundException(marksId);
        }
        marksRepository.deleteById(marksId);
    }
}
