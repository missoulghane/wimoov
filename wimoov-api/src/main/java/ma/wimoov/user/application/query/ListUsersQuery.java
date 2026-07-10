package ma.wimoov.user.application.query;

import ma.wimoov.shared.domain.pagination.PageRequest;
import ma.wimoov.user.domain.valueobject.UserSearchCriteria;

public record ListUsersQuery(PageRequest pageRequest, UserSearchCriteria criteria) {
}
