package backend.academy.linktracker.scrapper.infrastructure.validation;

import backend.academy.linktracker.scrapper.infrastructure.validation.implementation.LinkValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = LinkValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface LinkValidate {
    String message() default
            "Ошибка обработки, ссылка должна указывать либо на репозиторий github, либо на вопрос stackoverflow";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
