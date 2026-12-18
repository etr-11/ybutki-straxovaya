package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public enum EventType {
    VUT("листок нетрудоспособности"), PUT("справка МСЭ"), DEATH("свидетельство о смерти");
    final String document;
    EventType(String document){this.document=document;}
    public List<String> requiredDocuments(){return List.of("заявление","паспорт","согласие",document);}
    static EventType parse(String event){
        return switch(event){
            case "ВУТ" -> VUT;
            case "ПУТ" -> PUT;
            case "СМЕРТЬ" -> DEATH;
            default -> throw new IllegalArgumentException(event);
        };
    }
}
