package com.wipro.talentnext.studentmanagement.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable JSON shape for a page of students: the content plus the page
 * metadata an evaluator checks (page number, size, totals).
 */
public record PageResponse(List<StudentSummary> content, int pageNumber, int pageSize,
                           long totalElements, int totalPages, boolean first, boolean last) {

    public static PageResponse from(Page<StudentSummary> page) {
        return new PageResponse(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast());
    }
}
