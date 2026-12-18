package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

/** Шаблонный метод: найти фрагмент, затем разобрать в нём даты. */
public abstract class AbstractRule implements ExtractionRule {
    private static final int HEAD = 1500;
    protected final String type;
    protected final String marker;
    protected final boolean markerInWholeText;
    protected final FuzzyMatcher matcher;
    protected AbstractRule(String type, String marker, boolean markerInWholeText, FuzzyMatcher matcher) {
        this.type = type;
        this.marker = marker;
        this.markerInWholeText = markerInWholeText;
        this.matcher = matcher;
    }
    @Override public String type() { return type; }
    @Override
    public boolean applies(String text) {
        String where = markerInWholeText || text.length() <= HEAD ? text : text.substring(0, HEAD);
        return matcher.find(marker, where, 0).isPresent();
    }
    @Override
    public final Optional<List<String>> extract(String text) {
        return fragment(text).map(this::parse).filter(d -> !d.isEmpty());
    }
    protected abstract Optional<String> fragment(String text);
    protected List<String> parse(String fragment) {
        return DateParser.findDates(fragment);
    }
}
