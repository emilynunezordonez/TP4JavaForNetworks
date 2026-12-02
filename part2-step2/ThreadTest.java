public class ThreadTest extends Thread {

    private int counter = 0;

    @Override
    public void run() {
        while (true) {
            System.out.println(getName() + ": " + counter++);
            try {
                sleep(100);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {

        String mode = (args.length > 0) ? args[0] : "start";

        switch (mode) {

            case "run": {
                ThreadTest t1 = new ThreadTest();
                ThreadTest t2 = new ThreadTest();
                t1.run();
                t2.run();
                break;
            }

            case "state": {
                ThreadTest t = new ThreadTest();
                System.out.println("Before start():     " + t.getState());
                t.start();
                System.out.println("Just after start(): " + t.getState());
                Thread.sleep(350);
                System.out.println("While sleeping:     " + t.getState());
                t.interrupt();
                t.join();
                System.out.println("After join():       " + t.getState());
                break;
            }

            default: {
                ThreadTest[] threads = new ThreadTest[3];
                for (int i = 0; i < threads.length; i++) {
                    threads[i] = new ThreadTest();
                    threads[i].start();
                }
                Thread.sleep(1000);
                for (ThreadTest t : threads) {
                    t.interrupt();
                }
                for (ThreadTest t : threads) {
                    t.join();
                }
                System.out.println("All threads finished.");
            }
        }
    }
}