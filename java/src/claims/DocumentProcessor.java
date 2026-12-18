package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class DocumentProcessor {
    private final List<ExtractionRule> rules=new ArrayList<>();
    public DocumentProcessor(){
        rules.add(new PhraseRangeRule("PUT","дата установления","группа инвалидности"));
        rules.add(new PhraseRangeRule("DEATH","умер","место"));
        rules.add(new PhraseRangeRule("VUT","освобождение от работы","к работе"));
        rules.add(new PhraseRangeRule("VUT","период нетрудоспособности","дней"));
        for(String key:List.of("снилс","номер элн","номер лн","электронный листок","тип элн"))
            rules.add(new PhraseRangeRule("VUT",key,""));
    }
    static String normalize(String s){
        String latin="aceopxykmtb", russian="асеорхукмтв";
        s=s.toLowerCase(Locale.ROOT).replace('ё','е');
        for(int i=0;i<latin.length();i++) s=s.replace(latin.charAt(i),russian.charAt(i));
        return s.trim().replaceAll("\\s+"," ");
    }
    public ProcessingResult process(EventType event,List<List<String>> files){
        var result=new ProcessingResult();
        var periods=new ArrayList<Period>();
        for(var pages:files){
            String text=normalize(String.join(" ",pages));
            var selected=rules.stream().filter(r->r.applies(text)).findFirst();
            if(selected.isEmpty()){result.problems.add("тип не определён");continue;}
            var rule=selected.get();
            var raw=rule.extract(text);
            if(raw.isEmpty()){result.problems.add("даты не найдены");continue;}
            try{
                var dates=raw.get().stream().map(DateParser::parse).toList();
                var type=EventType.valueOf(rule.type());
                if(type==EventType.VUT) periods.addAll(PeriodMerger.toPeriods(dates));
                else for(var date:dates){
                    String value=date.format(DateParser.FORMAT);
                    String old=result.dates.put(type,value);
                    if(old!=null && !old.equals(value)) result.problems.add("разные даты");
                }
            }catch(DateTimeException | NumberFormatException e){result.problems.add("неверная дата");}
            catch(IllegalArgumentException e){result.problems.add(e.getMessage());}
        }
        result.period=PeriodMerger.mergeFirst(periods,result.problems);
        result.period.ifPresent(p->result.dates.put(EventType.VUT,p.end().format(DateParser.FORMAT)));
        CompletenessChecker.checkEvent(event,result);
        return result;
    }
}
