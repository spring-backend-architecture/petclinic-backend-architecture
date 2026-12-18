package dev.dmitriirussu.petclinic.auth.server.infrastructure.support;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import javax.sql.DataSource;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class SecurityConfig {

    // Chain 1: authorization server protocol endpoints (/oauth2/**, /.well-known/**, /userinfo).
    @Bean
    @Order(1)
    SecurityFilterChain authorizationServerChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfigurer configurer
                = new OAuth2AuthorizationServerConfigurer();

        http
                .securityMatcher(configurer.getEndpointsMatcher())
                .with(configurer, as -> as.oidc(Customizer.withDefaults()))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                // Validates the access token on /userinfo.
                .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults()))
                // Browser requests to /oauth2/authorize are sent to our own sign-in page.
                .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));

        return http.build();
    }

    // Chain 2: our UI (sign-in, registration, account pages).
    @Bean
    @Order(2)
    SecurityFilterChain defaultChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/error").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        // false: after sign-in go back to the saved /oauth2/authorize request.
                        .defaultSuccessUrl("/", false))
                .build();
    }

    /*Standard manager: works with the users/authorities schema as is.
    Used for registration (createUser) and password change (changePassword).
    Its own AuthenticationManager re-checks the old password by account key (UUID),
    so it deliberately does not go through the login bridge below.*/
    @Bean
    JdbcUserDetailsManager jdbcUserDetailsManager(
            DataSource dataSource,
            PasswordEncoder passwordEncoder) {

        var users = new JdbcUserDetailsManager(dataSource);

        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(passwordEncoder);

        users.setAuthenticationManager(new ProviderManager(provider));

        return users;
    }

    /*Bridge between what a person types (any of their logins) and the account key
    (UUID in users.username). loadUserByUsername(UUID) returns a regular User whose
    getUsername() is the UUID, so the principal name and the token "sub" are the UUID
    and do not depend on adding, removing or changing logins.*/
    @Bean
    UserDetailsService loginUserDetailsService(JdbcClient jdbc, JdbcUserDetailsManager users) {
        return login -> {
            String userId = jdbc.sql("select user_id from logins where login = :login")
                    .param("login", Logins.normalize(login))
                    .query(String.class)
                    .optional()
                    .orElseThrow(() -> new UsernameNotFoundException(login));
            return users.loadUserByUsername(userId);
        };
    }

    /*Two UserDetailsService beans (the manager and our bridge) cannot be resolved
    automatically, so the provider used for sign-in is configured explicitly.*/
    @Bean
    DaoAuthenticationProvider daoAuthenticationProvider(
            @Qualifier("loginUserDetailsService") UserDetailsService loginUserDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(loginUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // Default JDBC storage: clients go to oauth2_registered_client.
    @Bean
    RegisteredClientRepository registeredClientRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }

    /*Default JDBC storage: codes and tokens go to oauth2_authorization,
    principal_name there is the account UUID.*/
    @Bean
    OAuth2AuthorizationService authorizationService(
            JdbcTemplate jdbcTemplate,
            RegisteredClientRepository registeredClientRepository) {
        return new JdbcOAuth2AuthorizationService(jdbcTemplate, registeredClientRepository);
    }

    @Bean
    OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer() {
        return context -> {
            boolean accessToken = OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType());
            boolean idToken = OidcParameterNames.ID_TOKEN.equals(context.getTokenType().getValue());
            if (!accessToken && !idToken) {
                return;
            }

            Set<String> roles = AuthorityUtils
                    .authorityListToSet(context.getPrincipal().getAuthorities())
                    .stream()
                    .filter(authority -> authority.startsWith("ROLE_"))
                    .map(authority -> authority.substring(5))
                    // HashSet: JDK immutable sets are not in the Jackson allowlist of JDBC storage
                    .collect(Collectors.toCollection(HashSet::new));

            context.getClaims().claim("roles", roles);
        };
    }
}
