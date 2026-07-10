package ma.wimoov.bus.application.port.in;

import ma.wimoov.bus.application.dto.BusView;
import ma.wimoov.bus.application.query.GetBusQuery;

public interface GetBusUseCase {

    BusView getBus(GetBusQuery query);
}
