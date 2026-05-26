package click.kamil;

import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.I_Result;
import java.util.concurrent.atomic.AtomicInteger;

@JCStressTest
@Outcome(id = "-1", expect = Expect.ACCEPTABLE, desc = "Object reference not published yet.")
@Outcome(id = "42", expect = Expect.ACCEPTABLE, desc = "Observed correctly initialized value.")
@Outcome(id = "0",  expect = Expect.ACCEPTABLE_INTERESTING, desc = "Loophole hit! Volatile constructor write reordered with normal publication store.")
@State
public class AtomicIntegerInitTest {

    // Unsafely published shared reference
    private AtomicInteger gap;

    @Actor
    public void writer() {
        // Line code compressed so the compiler sees the volatile write
        // and the reference assignment immediately next to each other.
        gap = new AtomicInteger(42);
    }

    @Actor
    public void reader(I_Result r) {
        AtomicInteger local = gap;
        if (local != null) {
            r.r1 = local.get(); // Volatile read
        } else {
            r.r1 = -1;
        }
    }
}


// mvn clean package
// java -jar target/jcstress.jar -v -t click.kamil.AtomicIntegerInitTest --jvmArgs "-XX:+StressLCM -XX:+StressGCM"

