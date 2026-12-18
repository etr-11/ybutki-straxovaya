package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class Bench {
    public static void main(String[] args){
        var processor=new DocumentProcessor();
        for(int n:new int[]{1000,2000,4000,8000}){
            for(String prefix:List.of("освобождение от работы 01.03.2025 10.03.2025 ","неизвестный документ ")){
                var files=List.of(List.of(prefix+"я".repeat(n-prefix.length())));
                long best=Long.MAX_VALUE;
                for(int run=0;run<3;run++){
                    long start=System.nanoTime();
                    for(int i=0;i<5;i++) processor.process(EventType.VUT,files);
                    best=Math.min(best,System.nanoTime()-start);
                }
                System.out.println(n+" "+prefix+" "+best/5e6+" ms/page");
            }
        }
    }
}
