package ma.wimoov.user.application.port.in;

import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.user.application.dto.UserView;
import ma.wimoov.user.application.query.ListUsersQuery;

public interface ListUsersUseCase {

    Page<UserView> listUsers(ListUsersQuery query);
}
