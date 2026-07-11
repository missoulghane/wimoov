package ma.wimoov.route.web.response;

import java.util.List;

import ma.wimoov.route.application.dto.RouteView;
import ma.wimoov.shared.domain.pagination.Page;

public record PagedRouteResponse(List<RouteResponse> content, int pageNumber, int pageSize, long totalElements,
                                  int totalPages) {

    public static PagedRouteResponse from(Page<RouteView> page) {
        List<RouteResponse> content = page.content().stream().map(RouteResponse::from).toList();
        return new PagedRouteResponse(content, page.pageNumber(), page.pageSize(), page.totalElements(), page.totalPages());
    }
}
