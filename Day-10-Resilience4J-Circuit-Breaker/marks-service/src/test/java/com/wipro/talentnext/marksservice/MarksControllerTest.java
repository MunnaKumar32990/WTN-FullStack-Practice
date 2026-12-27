package com.wipro.talentnext.marksservice;

import com.wipro.talentnext.marksservice.controller.MarksController;
import com.wipro.talentnext.marksservice.exception.MarksNotFoundException;
import com.wipro.talentnext.marksservice.model.Marks;
import com.wipro.talentnext.marksservice.service.MarksService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MarksController.class)
class MarksControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MarksService marksService;

    @Test
    void getAllMarksReturns200() throws Exception {
        Marks marks = new Marks(1L, "Java Programming", 92.5, 100.0);
        marks.setMarksId(1L);
        when(marksService.getAllMarks()).thenReturn(List.of(marks));

        mockMvc.perform(get("/marks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value("Java Programming"));
    }

    @Test
    void getMarksByStudentReturns200() throws Exception {
        Marks marks = new Marks(1L, "Spring Boot", 90.0, 100.0);
        marks.setMarksId(2L);
        when(marksService.getMarksByStudentId(1L)).thenReturn(List.of(marks));

        mockMvc.perform(get("/marks/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(1));
    }

    @Test
    void getMissingMarksReturns404() throws Exception {
        when(marksService.getMarksById(9999L))
                .thenThrow(new MarksNotFoundException(9999L));

        mockMvc.perform(get("/marks/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createMarksReturns201() throws Exception {
        Marks saved = new Marks(2L, "DBMS", 85.0, 100.0);
        saved.setMarksId(4L);
        when(marksService.createMarks(any(Marks.class))).thenReturn(saved);

        mockMvc.perform(post("/marks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":2,\"subject\":\"DBMS\","
                                + "\"marksObtained\":85.0,\"maxMarks\":100.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.marksId").value(4));
    }

    @Test
    void deleteMarksReturns204() throws Exception {
        mockMvc.perform(delete("/marks/1"))
                .andExpect(status().isNoContent());
    }
}
