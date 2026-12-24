import java.util.*;

class FunRand {
    static double exp(double mean) {
        return -mean * Math.log(1 - Math.random());
    }
}

class Element {
    double tcurr = 0, tnext = 0, delayMean;
    int state = 0, quantity = 0;

    Element(double delay) { delayMean = delay; }

    double getDelay() { return FunRand.exp(delayMean); }
    void inAct() { }
    void outAct() { quantity++; }
    void doStatistics(double delta) { }
}

class Create extends Element {
    List<Process> cashiers;

    Create(double delay, List<Process> cashiers) {
        super(delay);
        this.cashiers = cashiers;
    }

    void outAct() {
        super.outAct();
        tnext = tcurr + getDelay();
        Process next = cashiers.get(0);
        for (Process p : cashiers)
            if (p.queue + p.state < next.queue + next.state)
                next = p;
        next.inAct();
    }
}

class Process extends Element {
    int queue = 0;
    double waitTime = 0, workTime = 0;

    Process(double delay) {
        super(delay);
        tnext = Double.MAX_VALUE;
    }

    void inAct() {
        if (state == 0) {
            state = 1;
            tnext = tcurr + getDelay();
        } else {
            queue++;
        }
    }

    void outAct() {
        super.outAct();
        state = 0;
        tnext = Double.MAX_VALUE;
        if (queue > 0) {
            queue--;
            state = 1;
            tnext = tcurr + getDelay();
        }
    }

    void doStatistics(double delta) {
        waitTime += queue * delta;
        workTime += state * delta;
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
                if (e.tnext < tnext)
                    tnext = e.tnext;

            for (Element e : list)
                e.doStatistics(tnext - tcurr);

            tcurr = tnext;
            for (Element e : list)
                e.tcurr = tcurr;

            for (Element e : list)
                if (e.tnext == tcurr)
                    e.outAct();
        }
        printResult();
    }

    void printResult() {
        double wait = 0, work = 0;
        int cashiers = list.size() - 1;
        for (Element e : list)
            if (e instanceof Process p) {
                wait += p.waitTime;
                work += p.workTime;
            }
        System.out.println("Кас: " + cashiers
                + ", час очікування = " + wait / list.get(0).quantity
                + ", середня черга до каси = " + wait / tcurr / cashiers
                + ", завантаження каси = " + work / tcurr / cashiers);
    }
}

public class SimModel {
    static void run(int cashiersNum) {
        List<Process> cashiers = new ArrayList<>();
        for (int i = 0; i < cashiersNum; i++)
            cashiers.add(new Process(4.5));

        List<Element> list = new ArrayList<>();
        list.add(new Create(1, cashiers));
        list.addAll(cashiers);

        Model model = new Model(list);
        model.simulate(480);
    }

    public static void main(String[] args) {
        for (int n = 5; n >= 3; n--)
            run(n);
    }
}
