package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public record Period(LocalDate start,LocalDate end) implements Comparable<Period>{
    public Period {
        if(start.isAfter(end)) throw new IllegalArgumentException("начало позже конца");
    }
    public int compareTo(Period other){return start.compareTo(other.start);}
}
