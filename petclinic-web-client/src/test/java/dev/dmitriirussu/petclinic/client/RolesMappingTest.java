package dev.dmitriirussu.petclinic.client;

import dev.dmitriirussu.petclinic.client.infrastructure.support.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Requires SecurityConfig.rolesFromIdToken() to be package-private
class RolesMappingTest {

    @Test
    void rolesClaimBecomesAuthorities() {
        var idToken = OidcIdToken.withTokenValue("t")
                .subject("00000000-0000-0000-0000-000000000001")
                .claim("roles", List.of("ADMIN"))
                .build();

        var authorities = SecurityConfig.rolesFromIdToken()
                .mapAuthorities(List.of(new OidcUserAuthority(idToken)))
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        assertThat(authorities).contains("ROLE_ADMIN");
    }
}

