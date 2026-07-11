package ma.wimoov.line.web.response;

import java.util.List;

import ma.wimoov.line.application.dto.LineView;
import ma.wimoov.shared.domain.pagination.Page;

public record PagedLineResponse(List<LineResponse> content, int pageNumber, int pageSize, long totalElements,
                                 int totalPages) {

    public static PagedLineResponse from(Page<LineView> page) {
        List<LineResponse> content = page.content().stream().map(LineResponse::from).toList();
        return new PagedLineResponse(content, page.pageNumber(), page.pageSize(), page.totalElements(), page.totalPages());
    }
}
