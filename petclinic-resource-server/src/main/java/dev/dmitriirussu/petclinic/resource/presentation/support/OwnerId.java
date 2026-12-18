package dev.dmitriirussu.petclinic.resource.presentation.support;

import java.lang.annotation.*;

@Documented
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface OwnerId {
    /** Name of the URI template variable; falls back to the current principal if absent. */
    String value() default "ownerId";
}

