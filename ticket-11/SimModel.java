import java.util.*;

class FunRand {
    static double exp(double mean) {
        return -mean * Math.log(1 - Math.random());
    }
}

class Element {
    double tcurr = 0, tnext = Double.MAX_VALUE;

    void outAct() { }
    void doStatistics(double delta) { }
    void printResult(double time) { }
}

class Robot extends Element {
    Master master;
    Reserve reserve;
    int state;
    static double working = 0;

    Robot(Master master, Reserve reserve) {
        this.master = master;
        this.reserve = reserve;
        inAct();
    }

    void inAct() {
        state = 1;
        tnext = tcurr + FunRand.exp(50);
    }

    void outAct() {
        state = 0;
        tnext = Double.MAX_VALUE;
        master.inAct(this);
        reserve.inAct();
    }

    void doStatistics(double delta) { working += state * delta; }
}

class Reserve extends Element {
    int state = 0;

    void inAct() {
        if (state == 0) {
            state = 1;
            tnext = tcurr + 10.0 / 60;
        }
    }

    void outAct() {
        state = 2;
        tnext = Double.MAX_VALUE;
    }

    void release() {
        state = 0;
        tnext = Double.MAX_VALUE;
    }

    void doStatistics(double delta) {
        if (state == 2)
            Robot.working += delta;
    }
}

class Master extends Element {
    Queue<Robot> robots = new LinkedList<>();
    Reserve reserve;
    double maintenance = 0;

    Master(Reserve reserve) { this.reserve = reserve; }

    void inAct(Robot robot) {
        robots.add(robot);
        if (robots.size() == 1)
            tnext = tcurr + FunRand.exp(15);
    }

    void outAct() {
        robots.poll().inAct();
        if (robots.isEmpty()) {
            tnext = Double.MAX_VALUE;
            reserve.release();
        } else {
            tnext = tcurr + FunRand.exp(15);
        }
    }

    void doStatistics(double delta) {
        maintenance += robots.size() * delta;
    }

    void printResult(double time) {
        System.out.println("Середня кількість працюючих роботів = "
                + Robot.working / time);
        System.out.println("Середня кількість роботів на ТО = "
                + maintenance / time);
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
        Reserve reserve = new Reserve();
        Master master = new Master(reserve);

        List<Element> list = new ArrayList<>();
        for (int i = 0; i < 3; i++)
            list.add(new Robot(master, reserve));
        list.add(reserve);
        list.add(master);

        Model model = new Model(list);
        model.simulate(1000000);
    }
}
