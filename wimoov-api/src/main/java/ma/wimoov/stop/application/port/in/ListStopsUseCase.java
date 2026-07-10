package ma.wimoov.stop.application.port.in;

import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.stop.application.dto.StopView;
import ma.wimoov.stop.application.query.ListStopsQuery;

public interface ListStopsUseCase {

    Page<StopView> listStops(ListStopsQuery query);
}
