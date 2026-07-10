package ma.wimoov.user.domain.repository;

import java.util.Optional;

import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;
import ma.wimoov.shared.domain.valueobject.EmailVO;
import ma.wimoov.user.domain.model.User;
import ma.wimoov.user.domain.valueobject.UserId;
import ma.wimoov.user.domain.valueobject.UserSearchCriteria;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(UserId id);

    Optional<User> findByEmail(EmailVO email);

    boolean existsByEmail(EmailVO email);

    Page<User> findAll(PageRequest pageRequest, UserSearchCriteria criteria);

    void deleteById(UserId id);
}
