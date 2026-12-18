package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public record Match(int start,int end,int errors) {}
