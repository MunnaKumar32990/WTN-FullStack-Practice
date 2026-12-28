package com.wipro.talentnext.marksservice.controller;

import com.wipro.talentnext.marksservice.exception.MarksNotFoundException;
import com.wipro.talentnext.marksservice.model.Marks;
import com.wipro.talentnext.marksservice.model.ReceivedStudentEvent;
import com.wipro.talentnext.marksservice.service.MarksService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/marks")
public class MarksController {

    private final MarksService marksService;

    public MarksController(MarksService marksService) {
        this.marksService = marksService;
    }

    @GetMapping
    public List<Marks> getAllMarks() {
        return marksService.getAllMarks();
    }

    @GetMapping("/{id}")
    public Marks getMarksById(@PathVariable Long id) {
        return marksService.getMarksById(id);
    }

    /** Student registration events consumed from Kafka. */
    @GetMapping("/events/received")
    public List<ReceivedStudentEvent> getReceivedStudentEvents() {
        return marksService.getReceivedStudentEvents();
    }

    @GetMapping("/student/{studentId}")
    public List<Marks> getMarksByStudentId(@PathVariable Long studentId) {
        return marksService.getMarksByStudentId(studentId);
    }

    @PostMapping
    public ResponseEntity<Marks> createMarks(@Valid @RequestBody Marks marks) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(marksService.createMarks(marks));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMarks(@PathVariable Long id) {
        marksService.deleteMarks(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(MarksNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(MarksNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "status", 404,
                "error", "Not Found",
                "message", ex.getMessage()));
    }
}
