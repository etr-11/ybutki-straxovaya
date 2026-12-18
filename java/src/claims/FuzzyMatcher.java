package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public interface FuzzyMatcher { Optional<Match> find(String phrase,String text,int from); }
