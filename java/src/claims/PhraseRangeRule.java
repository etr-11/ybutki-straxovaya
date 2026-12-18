package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class PhraseRangeRule extends AbstractRule {
    private final String stop;
    public PhraseRangeRule(String type,String marker,String stop){
        super(type,marker,true,new SellersMatcher());
        this.stop=stop;
    }
    private FuzzyMatcher exactOrFuzzy(){
        if(marker.length()>5) return matcher;
        return (phrase,text,from)->{
            var m=Pattern.compile("(?U)\\b"+Pattern.quote(phrase)+"\\b").matcher(text);
            return m.find(from)?Optional.of(new Match(m.start(),m.end(),0)):Optional.empty();
        };
    }
    public boolean applies(String text){return exactOrFuzzy().find(marker,text,0).isPresent();}
    protected Optional<String> fragment(String text){
        return exactOrFuzzy().find(marker,text,0).map(hit->{
            if(marker.equals("тип элн")) return text.substring(0,hit.start());
            String part=text.substring(hit.end());
            if(stop.isEmpty()) return part;
            return part.substring(0,matcher.find(stop,part,0).map(Match::start).orElse(part.length()));
        });
    }
}
