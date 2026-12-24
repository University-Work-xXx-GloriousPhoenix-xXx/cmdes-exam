import java.util.*;
import java.util.function.DoubleSupplier;

class FunRand {
    static double exp(double mean) {
        return -mean * Math.log(1 - Math.random());
    }

    static double unif(double min, double max) {
        return min + (max - min) * Math.random();
    }
}

class Element {
    String name;
    DoubleSupplier delay;
    double tcurr = 0, tnext = 0;
    int quantity = 0;
    List<Element> next = new ArrayList<>();
    List<Double> probability = new ArrayList<>();

    Element(String name, DoubleSupplier delay) {
        this.name = name;
        this.delay = delay;
    }

    void addNext(Element e, double p) {
        next.add(e);
        probability.add(p);
    }

    void goNext() {
        double r = Math.random();
        for (int i = 0; i < next.size(); i++) {
            r -= probability.get(i);
            if (r < 0) {
                next.get(i).inAct();
                return;
            }
        }
    }

    void inAct() { }
    void outAct() { quantity++; }
    void doStatistics(double delta) { }
    void printResult(double time) { }
}

class Create extends Element {
    Create(String name, DoubleSupplier delay) { super(name, delay); }

    void outAct() {
        super.outAct();
        tnext = tcurr + delay.getAsDouble();
        goNext();
    }
}

class Process extends Element {
    double[] channel;
    int queue = 0, maxQueue, failure = 0;
    double meanQueue = 0, meanLoad = 0;

    Process(String name, DoubleSupplier delay, int channels, int maxQueue) {
        super(name, delay);
        this.maxQueue = maxQueue;
        channel = new double[channels];
        Arrays.fill(channel, Double.MAX_VALUE);
        tnext = Double.MAX_VALUE;
    }

    int findChannel(double time) {
        for (int i = 0; i < channel.length; i++)
            if (channel[i] == time)
                return i;
        return -1;
    }

    void start(int i) {
        channel[i] = tcurr + delay.getAsDouble();
    }

    void updateTnext() {
        tnext = Arrays.stream(channel).min().getAsDouble();
    }

    void inAct() {
        int i = findChannel(Double.MAX_VALUE);
        if (i >= 0)
            start(i);
        else if (queue < maxQueue)
            queue++;
        else
            failure++;
        updateTnext();
    }

    void outAct() {
        super.outAct();
        int i = findChannel(tcurr);
        channel[i] = Double.MAX_VALUE;
        if (queue > 0) {
            queue--;
            start(i);
        }
        updateTnext();
        goNext();
    }

    int busy() {
        int n = 0;
        for (double t : channel)
            if (t < Double.MAX_VALUE)
                n++;
        return n;
    }

    void doStatistics(double delta) {
        meanQueue += queue * delta;
        meanLoad += busy() * delta;
    }

    void printResult(double time) {
        System.out.println(name
                + ": середня черга = " + meanQueue / time
                + ", завантаження = " + meanLoad / time / channel.length
                + ", ймовірність відмови = "
                + (double) failure / (quantity + busy() + queue + failure));
    }
}

class CarCreate extends Create {
    Process car1, car2, hall;

    CarCreate(DoubleSupplier delay, Process car1, Process car2,
              Process hall) {
        super("Клієнти на автомобілях", delay);
        this.car1 = car1;
        this.car2 = car2;
        this.hall = hall;
    }

    void goNext() {
        boolean free1 = car1.queue < car1.maxQueue;
        boolean free2 = car2.queue < car2.maxQueue;
        int n1 = car1.queue + car1.busy();
        int n2 = car2.queue + car2.busy();
        if (free1 && (n1 <= n2 || !free2))
            car1.inAct();
        else if (free2)
            car2.inAct();
        else
            hall.inAct();
    }
}

class Model {
    List<Element> list;
    double tcurr = 0, tnext;

    Model(List<Element> list) { this.list = list; }

    void simulate(double timeModeling) {
        while (tcurr < timeModeling) {
            tnext = Double.MAX_VALUE;
            for (Element e : list)
                tnext = Math.min(tnext, e.tnext);

            for (Element e : list)
                e.doStatistics(tnext - tcurr);

            tcurr = tnext;
            for (Element e : list)
                e.tcurr = tcurr;

            for (Element e : list)
                if (e.tnext == tcurr)
                    e.outAct();
        }
        for (Element e : list)
            e.printResult(tcurr);
    }
}

public class SimModel {
    public static void main(String[] args) {
        Process car1 = new Process("Автокасир 1",
                () -> FunRand.exp(0.5), 1, 3);
        Process car2 = new Process("Автокасир 2",
                () -> FunRand.exp(0.5), 1, 4);
        Process hall = new Process("Касири в банку",
                () -> FunRand.unif(0.1, 1.2), 2, 7);

        Create cars = new CarCreate(() -> FunRand.exp(0.75),
                car1, car2, hall);
        Create walkers = new Create("Інші клієнти",
                () -> FunRand.exp(0.5));
        walkers.addNext(hall, 1);

        Model model = new Model(List.of(cars, walkers, car1, car2, hall));
        model.simulate(100000);
        System.out.println("Ймовірність піти не обслугованим = "
                + (double) hall.failure / (cars.quantity + walkers.quantity));
    }
}
