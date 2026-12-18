package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class Tests {
    public static void main(String[] args) throws Exception {
        var processor=new DocumentProcessor();
        int n=0;
        for(String row:java.nio.file.Files.readAllLines(java.nio.file.Path.of("docs/cases.tsv"))){
            n++;
            String[] fields=row.split("\t");
            var event=EventType.parse(fields[0]);
            String text=fields[1],expected=fields[2];
            if(text.startsWith("@")){
                var missing=CompletenessChecker.missing(event,List.of(text.substring(1).split(",")));
                String request=CompletenessChecker.buildRequest(missing);
                assert expected.equals("OK")?request.isEmpty():request.contains(expected):row;
            }else{
                var r=processor.process(event,List.of(List.of(text.split("~"))));
                if(Character.isDigit(expected.charAt(0))){
                    assert !r.needsReview() && expected.equals(r.dates.get(event)):row+" "+r;
                }else assert r.problems.contains(expected):row+" "+r;
                if(expected.equals("разрыв")) assert r.dates.get(event).equals("10.03.2025");
            }
        }
        assert new SellersMatcher().find("маркер","текст маркeр",0).orElseThrow().errors()==1;
        System.out.println("Java OK: "+(n+1));
    }
}
