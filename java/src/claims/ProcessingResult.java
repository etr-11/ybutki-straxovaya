package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class ProcessingResult {
    public final Map<EventType,String> dates=new EnumMap<>(EventType.class);
    public final List<String> problems=new ArrayList<>();
    public Optional<Period> period=Optional.empty();
    public boolean needsReview(){return !problems.isEmpty();}
    public String toString(){return dates+" "+period+" "+problems;}
}
