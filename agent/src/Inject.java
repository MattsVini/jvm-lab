import com.sun.tools.attach.VirtualMachine;

import java.nio.file.Path;

/** Injects an agent jar into a running JVM. Usage: java Inject <pid> <agent.jar> */
public class Inject {

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("usage: java Inject <pid> <agent.jar>");
            System.exit(1);
        }
        // The path is resolved by the target JVM, so it has to be absolute.
        String jar = Path.of(args[1]).toAbsolutePath().toString();

        VirtualMachine vm = VirtualMachine.attach(args[0]);
        try {
            vm.loadAgent(jar);
            System.out.println("injected " + jar + " into pid " + args[0]);
        } finally {
            vm.detach();
        }
    }
}
