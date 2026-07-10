package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.dto.UserView;
import ma.wimoov.user.application.query.GetUserQuery;

public interface GetUserUseCase {

    UserView getUser(GetUserQuery query);
}
