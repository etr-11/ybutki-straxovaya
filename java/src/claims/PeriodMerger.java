package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class PeriodMerger {
    static List<Period> toPeriods(List<LocalDate> dates){
        if(dates.size()%2!=0) throw new IllegalArgumentException("нечётное число дат");
        var pairs=new ArrayList<Period>();
        for(int i=0;i<dates.size();i+=2) pairs.add(new Period(dates.get(i),dates.get(i+1)));
        return pairs;
    }
    static Optional<Period> mergeFirst(List<Period> periods,List<String> problems){
        if(periods.isEmpty()) return Optional.empty();
        Collections.sort(periods);
        Period first=periods.get(0);
        for(Period next:periods){
            if(next.start().isAfter(first.end().plusDays(1))){
                problems.add("разрыв");
                break;
            }
            if(next.end().isAfter(first.end())) first=new Period(first.start(),next.end());
        }
        return Optional.of(first);
    }
}
