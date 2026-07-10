package ma.wimoov.stop.application.port.in;

import ma.wimoov.stop.application.dto.StopView;
import ma.wimoov.stop.application.query.GetStopQuery;

public interface GetStopUseCase {

    StopView getStop(GetStopQuery query);
}
