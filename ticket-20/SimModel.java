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

class Create extends Element {
    double mean;
    Road road;

    Create(double mean, Road road) {
        this.mean = mean;
        this.road = road;
        tnext = FunRand.exp(mean);
    }

    void outAct() {
        tnext = tcurr + FunRand.exp(mean);
        road.inAct();
    }
}

class TrafficLight extends Element {
    double[] duration = {100, 55, 120, 55};
    int phase = 0;
    List<Road> roads = new ArrayList<>();

    TrafficLight() { tnext = duration[0]; }

    void outAct() {
        phase = (phase + 1) % 4;
        tnext = tcurr + duration[phase];
        for (Road r : roads)
            r.move();
    }
}

class Road extends Element {
    String name;
    TrafficLight light;
    int greenPhase, state = 0, queue = 0, quantity = 0;
    double waitTime = 0;

    Road(String name, TrafficLight light, int greenPhase) {
        this.name = name;
        this.light = light;
        this.greenPhase = greenPhase;
        light.roads.add(this);
    }

    void inAct() {
        quantity++;
        queue++;
        move();
    }

    void move() {
        if (state == 0 && queue > 0 && light.phase == greenPhase) {
            queue--;
            state = 1;
            tnext = tcurr + 2;
        }
    }

    void outAct() {
        state = 0;
        tnext = Double.MAX_VALUE;
        move();
    }

    void doStatistics(double delta) { waitTime += queue * delta; }

    void printResult(double time) {
        System.out.println(name + ": середній час очікування = "
                + waitTime / quantity);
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
        TrafficLight light = new TrafficLight();
        Road road1 = new Road("Напрямок 1", light, 0);
        Road road2 = new Road("Напрямок 2", light, 2);
        Create create1 = new Create(12, road1);
        Create create2 = new Create(9, road2);

        Model model = new Model(List.of(light, create1, create2,
                road1, road2));
        model.simulate(1000000);
    }
}
