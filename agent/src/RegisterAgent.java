import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.time.LocalTime;

/**
 * A minimal Java agent. It registers (prints) the classes of the target JVM.
 * It only observes: no bytecode is changed.
 */
public class RegisterAgent {

    // Entry point when the jar is loaded at startup: java -javaagent:agent.jar ...
    public static void premain(String args, Instrumentation inst) {
        register("startup", inst);
    }

    // Entry point when the jar is injected into a JVM that is already running.
    public static void agentmain(String args, Instrumentation inst) {
        register("attach", inst);
    }

    private static void register(String mode, Instrumentation inst) {
        log("agent loaded, mode=" + mode + ", pid=" + ProcessHandle.current().pid());

        // Classes that were loaded before the agent arrived.
        for (Class<?> c : inst.getAllLoadedClasses()) {
            if (c.getClassLoader() == ClassLoader.getSystemClassLoader() && c != RegisterAgent.class) {
                log("already loaded: " + c.getName());
            }
        }

        // From now on, the JVM calls this for every new class.
        inst.addTransformer(new ClassFileTransformer() {
            @Override
            public byte[] transform(ClassLoader loader, String name, Class<?> redefined,
                                    ProtectionDomain domain, byte[] bytecode) {
                if (loader == ClassLoader.getSystemClassLoader()) {
                    log("new class: " + name + " (" + bytecode.length + " bytes)");
                }
                return null; // null = keep the class as it is
            }
        });
    }

    private static void log(String message) {
        System.out.println("[agent " + LocalTime.now().withNano(0) + "] " + message);
    }
}
