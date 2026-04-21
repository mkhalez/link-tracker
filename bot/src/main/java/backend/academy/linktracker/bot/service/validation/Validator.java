package backend.academy.linktracker.bot.service.validation;

import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class Validator {
    private static final Pattern githubPattern =
            Pattern.compile("^(https?://)?(www\\.)?github\\.com/[\\w.-]+/[\\w.-]+/?$");
    private static final Pattern stackoverflowPattern =
            Pattern.compile("^(https?://)?(www\\.)?stackoverflow\\.com/questions/\\d+(/[\\w-]+?)/?$");

    public boolean validate(String value) {
        if (value == null || value.isBlank()) return false;

        return githubPattern.matcher(value).matches()
                || stackoverflowPattern.matcher(value).matches();
    }
}
