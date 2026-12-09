package vectordraw.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Entry point.
 *   java -jar vector-editor.jar                 interactive mode
 *   java -jar vector-editor.jar demo.txt        run a script, then exit
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) throws IOException {
        System.setProperty("java.awt.headless", "true");
        CommandLineInterface cli = new CommandLineInterface(new Editor(), System.out);
        if (args.length > 0) {
            cli.execute("run \"" + args[0] + "\"");
            return;
        }
        System.out.println("VectorDraw - CLI vector drawing & diagram editor. Type 'help' for commands.");
        cli.run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), true);
        System.out.println("Bye.");
    }
}
