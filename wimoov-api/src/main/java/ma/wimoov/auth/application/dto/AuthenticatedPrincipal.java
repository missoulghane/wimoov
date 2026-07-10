package ma.wimoov.auth.application.dto;

import java.util.Set;

import ma.wimoov.shared.domain.valueobject.EntityId;

public record AuthenticatedPrincipal(EntityId userId, Set<String> authorities) {
}
