/** Target for the agent: loads one new class after 20 seconds, then keeps running. */
public class DemoApp {

    static class LateClass {
        static String hello() {
            return "LateClass is in use";
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("demo running, pid " + ProcessHandle.current().pid());
        for (int second = 1; ; second++) {
            Thread.sleep(1000);
            if (second == 20) {
                System.out.println(LateClass.hello());
            }
        }
    }
}
