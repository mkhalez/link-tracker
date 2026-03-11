package backend.academy.linktracker.scrapper.infrastructure.validation.implementation;

import backend.academy.linktracker.scrapper.infrastructure.validation.LinkValidate;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;


public class LinkValidator implements ConstraintValidator<LinkValidate, String> {
    private static final Pattern githubPattern = Pattern.compile("^(https?://)?(www\\.)?github\\.com/(?<owner>[\\w.-]+)/(?<repo>[\\w.-]+)/?$");
    private static final Pattern stackoverflowPattern = Pattern.compile("^(https?://)?(www\\.)?stackoverflow\\.com/questions/(?<id>\\d+)(/(?<title>[\\w-]+))?/?$");

    @Override
    public void initialize(LinkValidate constraintAnnotation) {}

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if(value == null || value.isBlank()) return false;

        return githubPattern.matcher(value).matches() || stackoverflowPattern.matcher(value).matches();
    }
}
