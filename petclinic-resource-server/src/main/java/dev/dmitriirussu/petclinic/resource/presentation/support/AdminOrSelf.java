package dev.dmitriirussu.petclinic.resource.presentation.support;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.*;

@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('ADMIN') or #ownerId.toString() == authentication.name")
public @interface AdminOrSelf {}

