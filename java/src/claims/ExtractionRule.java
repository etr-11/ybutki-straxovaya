package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public interface ExtractionRule {
    String type();
    boolean applies(String text);
    Optional<List<String>> extract(String text);
}
