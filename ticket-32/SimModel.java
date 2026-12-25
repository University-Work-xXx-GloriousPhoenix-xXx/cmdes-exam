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

class Bank {
    int clients = 0, failure = 0;
}

class Entrance extends Create {
    Bank bank;

    Entrance(DoubleSupplier delay, Bank bank) {
        super("Надходження", delay);
        this.bank = bank;
    }

    void goNext() {
        if (bank.clients > 15) {
            bank.failure++;
        } else {
            bank.clients++;
            super.goNext();
        }
    }
}

class Cashiers extends Process {
    Bank bank;

    Cashiers(DoubleSupplier delay, Bank bank) {
        super("Касири", delay, 2, Integer.MAX_VALUE);
        this.bank = bank;
    }

    void goNext() {
        if (Math.random() < 0.2)
            super.goNext();
        else
            bank.clients--;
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
        Bank bank = new Bank();
        Create create = new Entrance(() -> FunRand.exp(3), bank);
        Process operator = new Process("Оператор",
                () -> FunRand.unif(1, 3), 1, Integer.MAX_VALUE);
        Process cashiers = new Cashiers(() -> FunRand.unif(2, 6), bank);

        create.addNext(operator, 1);
        operator.addNext(cashiers, 1);
        cashiers.addNext(operator, 1);

        Model model = new Model(List.of(create, operator, cashiers));
        model.simulate(100000);
        System.out.println("Відмовились від обслуговування = "
                + bank.failure);
    }
}
