package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class DateParser {
    static final Pattern DATE=Pattern.compile("(?<!\\d)\\d{1,2}(?:[.,-]\\d{1,2}[.,-]| [а-я]+ )\\d{4}(?!\\d)");
    static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("dd.MM.uuuu");
    static List<String> findDates(String text){
        return DATE.matcher(text).results().map(MatchResult::group).toList();
    }
    static LocalDate parse(String value){
        String[] parts=value.split("[., -]");
        var months=List.of("января февраля марта апреля мая июня июля августа сентября октября ноября декабря".split(" "));
        int month=months.indexOf(parts[1])+1;
        if(month==0) month=Integer.parseInt(parts[1]);
        return LocalDate.of(Integer.parseInt(parts[2]),month,Integer.parseInt(parts[0]));
    }
}
