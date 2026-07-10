package ma.wimoov.bus.application.port.in;

import ma.wimoov.bus.application.dto.BusView;
import ma.wimoov.bus.application.query.ListBusesQuery;
import ma.wimoov.shared.domain.pagination.Page;

public interface ListBusesUseCase {

    Page<BusView> listBuses(ListBusesQuery query);
}
