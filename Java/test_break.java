import java.util.List;
import com.craftinginterpreters.lox.*;

public class test_break {
    public static void main(String[] args) {
        // Test 1: break outside loop (should error)
        String code1 = "break;";
        testParse(code1, "Test 1 - break outside loop:");

        // Test 2: break inside while loop (should work)
        String code2 = "while (true) { break; }";
        testParse(code2, "Test 2 - break inside while:");

        // Test 3: break inside for loop (should work)
        String code3 = "for (var i = 0; i < 10; i = i + 1) { break; }";
        testParse(code3, "Test 3 - break inside for:");

        // Test 4: nested loops (should work)
        String code4 = "while (true) { for (var i = 0; i < 10; i = i + 1) { break; } }";
        testParse(code4, "Test 4 - break in nested loops:");
    }

    static void testParse(String code, String testName) {
        System.out.println(testName);
        try {
            Scanner scanner = new Scanner(code);
            List<Token> tokens = scanner.scanTokens();
            Parser parser = new Parser(tokens);
            List<Stmt> statements = parser.parse();
            System.out.println("  ✅ Parse successful");
        } catch (Exception e) {
            System.out.println("  ❌ Parse error: " + e.getMessage());
        }
        System.out.println();
    }
}
