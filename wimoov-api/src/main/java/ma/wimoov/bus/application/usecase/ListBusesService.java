package ma.wimoov.bus.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.bus.application.dto.BusView;
import ma.wimoov.bus.application.port.in.ListBusesUseCase;
import ma.wimoov.bus.application.query.ListBusesQuery;
import ma.wimoov.bus.domain.repository.BusRepository;
import ma.wimoov.shared.domain.pagination.Page;

@Component
public class ListBusesService implements ListBusesUseCase {

    private final BusRepository busRepository;

    public ListBusesService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BusView> listBuses(ListBusesQuery query) {
        return busRepository.findAll(query.pageRequest()).map(BusView::from);
    }
}
