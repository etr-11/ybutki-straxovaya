package claims;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.util.regex.*;

/**
 * Приближённый поиск подстроки по алгоритму Селлерса (расстояние Левенштейна).
 * Допустимое число ошибок: max(1, длина фразы / 6). Сложность O(n*m), память O(n).
 */
public final class SellersMatcher implements FuzzyMatcher {
    @Override
    public Optional<Match> find(String phrase, String text, int from) {
        if (from > text.length()) return Optional.empty();
        String t = text.substring(from);
        int m = phrase.length(), n = t.length(), k = Math.max(1, m / 6);
        int[] prevD = new int[n + 1], curD = new int[n + 1];
        int[] prevS = new int[n + 1], curS = new int[n + 1];
        for (int j = 0; j <= n; j++) { prevD[j] = 0; prevS[j] = j; }
        for (int i = 1; i <= m; i++) {
            curD[0] = i; curS[0] = 0;
            for (int j = 1; j <= n; j++) {
                int diag = prevD[j - 1] + (phrase.charAt(i - 1) == t.charAt(j - 1) ? 0 : 1);
                int up = prevD[j] + 1;
                int left = curD[j - 1] + 1;
                if (diag <= up && diag <= left) { curD[j] = diag; curS[j] = prevS[j - 1]; }
                else if (up <= left) { curD[j] = up; curS[j] = prevS[j]; }
                else { curD[j] = left; curS[j] = curS[j - 1]; }
            }
            int[] tmp = prevD; prevD = curD; curD = tmp;
            tmp = prevS; prevS = curS; curS = tmp;
        }
        Match best = null;
        for (int j = 0; j <= n; j++) {
            if (prevD[j] <= k && (best == null || prevD[j] < best.errors())) {
                best = new Match(prevS[j] + from, j + from, prevD[j]);
            }
        }
        return Optional.ofNullable(best);
    }
}
