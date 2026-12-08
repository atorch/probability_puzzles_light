import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.mariuszgromada.math.mxparser.Expression;

/**
 * Fills in mXparser's value for each expression in tool/src/test/resources/mxparser-reference.tsv,
 * which MxparserReferenceTest compares AnswerExpression against.
 *
 * <p>This is not part of the tool (LightOS tools are Kotlin only, and can't depend on mXparser):
 * it runs on a computer, with the mXparser 4.2.0 jar that the Android app uses, from a checkout of
 * https://github.com/atorch/probability_puzzles. From the root of this repo:
 *
 * <pre>
 * java -cp ../probability_puzzles/app/libs/mXparser-v.4.2.0-jdk.1.7.jar \
 *     tool/scripts/MxparserReference.java \
 *     < tool/src/test/resources/mxparser-reference.tsv > /tmp/mxparser-reference.tsv
 * mv /tmp/mxparser-reference.tsv tool/src/test/resources/
 * </pre>
 *
 * <p>Comments (lines that start with #) and blank lines are copied as they are. Every other line
 * is an expression, optionally followed by a tab and an old value, which is replaced with
 * mXparser's value: a number, NaN or Infinity, or "invalid" if mXparser rejects the syntax.
 */
public class MxparserReference {
    public static void main(String[] args) throws Exception {
        BufferedReader in =
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(System.out, true, "UTF-8");
        String line;
        while ((line = in.readLine()) != null) {
            if (line.isEmpty() || line.startsWith("#")) {
                out.println(line);
                continue;
            }
            int tab = line.indexOf('\t');
            String expression = tab < 0 ? line : line.substring(0, tab);
            Expression parsed = new Expression(expression);
            String value =
                    parsed.checkSyntax() ? Double.toString(parsed.calculate()) : "invalid";
            out.println(expression + "\t" + value);
        }
    }
}
