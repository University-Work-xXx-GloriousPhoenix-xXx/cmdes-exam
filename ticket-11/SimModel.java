import java.util.*;
import java.util.function.DoubleSupplier;

class FunRand {
    static double exp(double mean) {
        return -mean * Math.log(1 - Math.random());
    }
}

class Place {
    int mark;
    double mean = 0;

    Place(int mark) { this.mark = mark; }
}

class Transition {
    DoubleSupplier delay;
    Place[] in, out;
    PriorityQueue<Double> timeOut = new PriorityQueue<>();
    double mean = 0;

    Transition(DoubleSupplier delay, Place[] in, Place[] out) {
        this.delay = delay;
        this.in = in;
        this.out = out;
    }

    boolean condition() {
        for (Place p : in)
            if (p.mark == 0)
                return false;
        return true;
    }

    void actIn(double tcurr) {
        for (Place p : in)
            p.mark--;
        timeOut.add(tcurr + delay.getAsDouble());
    }

    void actOut() {
        timeOut.poll();
        for (Place p : out)
            p.mark++;
    }

    double minTime() {
        return timeOut.isEmpty() ? Double.MAX_VALUE : timeOut.peek();
    }
}

class Model {
    List<Place> places;
    List<Transition> transitions;
    double tcurr = 0, tnext;

    Model(List<Place> places, List<Transition> transitions) {
        this.places = places;
        this.transitions = transitions;
    }

    void simulate(double timeModeling) {
        input();
        while (tcurr < timeModeling) {
            tnext = Double.MAX_VALUE;
            for (Transition t : transitions)
                tnext = Math.min(tnext, t.minTime());

            doStatistics(tnext - tcurr);
            tcurr = tnext;

            output();
            input();
        }
    }

    void input() {
        for (Transition t : transitions)
            while (t.condition())
                t.actIn(tcurr);
    }

    void output() {
        for (Transition t : transitions)
            while (t.minTime() == tcurr)
                t.actOut();
    }

    void doStatistics(double delta) {
        for (Place p : places)
            p.mean += p.mark * delta;
        for (Transition t : transitions)
            t.mean += t.timeOut.size() * delta;
    }
}

public class SimModel {
    static Place[] set(Place... places) { return places; }

    public static void main(String[] args) {
        Place p1 = new Place(3);
        Place p2 = new Place(0);
        Place p3 = new Place(1);
        Place p4 = new Place(0);
        Place p5 = new Place(1);
        Place p6 = new Place(0);
        Place p7 = new Place(0);

        Transition t1 = new Transition(() -> FunRand.exp(50),
                set(p1), set(p2, p4));
        Transition t2 = new Transition(() -> FunRand.exp(15),
                set(p2, p3), set(p1, p3, p7));
        Transition t3 = new Transition(() -> 10.0 / 60,
                set(p4, p5), set(p6));
        Transition t4 = new Transition(() -> 0,
                set(p6, p7), set(p5));

        Model model = new Model(List.of(p1, p2, p3, p4, p5, p6, p7),
                List.of(t1, t2, t3, t4));
        model.simulate(1000000);

        System.out.println("Середня кількість працюючих роботів = "
                + (t1.mean + p6.mean) / model.tcurr);
        System.out.println("Середня кількість роботів на ТО = "
                + (p2.mean + t2.mean) / model.tcurr);
    }
}
