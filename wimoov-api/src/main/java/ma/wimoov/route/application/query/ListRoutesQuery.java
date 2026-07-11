package ma.wimoov.route.application.query;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.shared.domain.pagination.PageRequest;

public record ListRoutesQuery(PageRequest pageRequest, LineId lineIdFilter) {
}
