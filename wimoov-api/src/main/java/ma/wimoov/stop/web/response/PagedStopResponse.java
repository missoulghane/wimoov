package ma.wimoov.stop.web.response;

import java.util.List;

import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.stop.application.dto.StopView;

public record PagedStopResponse(List<StopResponse> content, int pageNumber, int pageSize, long totalElements,
                                 int totalPages) {

    public static PagedStopResponse from(Page<StopView> page) {
        List<StopResponse> content = page.content().stream().map(StopResponse::from).toList();
        return new PagedStopResponse(content, page.pageNumber(), page.pageSize(), page.totalElements(), page.totalPages());
    }
}
