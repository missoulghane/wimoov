package ma.wimoov.bus.web.response;

import java.util.List;

import ma.wimoov.bus.application.dto.BusView;
import ma.wimoov.shared.domain.pagination.Page;

public record PagedBusResponse(List<BusResponse> content, int pageNumber, int pageSize, long totalElements,
                                int totalPages) {

    public static PagedBusResponse from(Page<BusView> page) {
        List<BusResponse> content = page.content().stream().map(BusResponse::from).toList();
        return new PagedBusResponse(content, page.pageNumber(), page.pageSize(), page.totalElements(), page.totalPages());
    }
}
