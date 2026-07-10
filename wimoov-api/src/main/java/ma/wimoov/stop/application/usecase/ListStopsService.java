package ma.wimoov.stop.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.stop.application.dto.StopView;
import ma.wimoov.stop.application.port.in.ListStopsUseCase;
import ma.wimoov.stop.application.query.ListStopsQuery;
import ma.wimoov.stop.domain.repository.StopRepository;

@Component
public class ListStopsService implements ListStopsUseCase {

    private final StopRepository stopRepository;

    public ListStopsService(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StopView> listStops(ListStopsQuery query) {
        return stopRepository.findAll(query.pageRequest()).map(StopView::from);
    }
}
