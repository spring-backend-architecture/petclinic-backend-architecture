package dev.dmitriirussu.petclinic.resource.presentation.support;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerMapping;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

import java.util.Objects;

public final class OwnerIdArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(OwnerId.class)
                && UUID.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest request,
            WebDataBinderFactory binderFactory
    ) {
        // Guaranteed by supportsParameter; requireNonNull satisfies @Nullable analysis
        OwnerId annotation = Objects.requireNonNull(parameter.getParameterAnnotation(OwnerId.class));

        String fromPath = pathVariable(request, annotation.value());
        if (fromPath != null) {
            return fromPath(fromPath);
        }

        return fromPrincipal(principalName(request));
    }

    private static UUID fromPath(String raw) {
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ex) {
            // Client error: malformed id in the URL
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid owner id", ex);
        }
    }

    private static UUID fromPrincipal(String name) {
        // Contract violation between auth server and resource server, not a client error
        if (name == null) {
            throw new IllegalStateException("Principal name is null");
        }
        try {
            return UUID.fromString(name);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Principal name is not a UUID", ex);
        }
    }

    private static String pathVariable(NativeWebRequest request, String name) {
        Object attribute = request.getAttribute(
                HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE,
                RequestAttributes.SCOPE_REQUEST
        );

        if (attribute instanceof Map<?, ?> variables
                && variables.get(name) instanceof String value) {
            return value;
        }

        return null;
    }

    private static String principalName(NativeWebRequest request) {
        Principal principal = request.getUserPrincipal();

        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return principal.getName();
    }
}
