package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class CompletenessChecker {
    public static List<String> missing(EventType event,List<String> attached){
        return event.requiredDocuments().stream().filter(x->attached.stream()
            .noneMatch(a->a.trim().equalsIgnoreCase(x))).toList();
    }
    public static String buildRequest(List<String> items){
        return items.isEmpty()?"":"Просим предоставить: "+String.join(", ",items);
    }
    public static void checkEvent(EventType type,ProcessingResult result){
        if(!result.dates.containsKey(type)) result.problems.add("нет нужной даты");
    }
}
