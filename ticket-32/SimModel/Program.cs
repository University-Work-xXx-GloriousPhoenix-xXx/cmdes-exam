using System.Text;

Console.OutputEncoding = Encoding.UTF8;

var bank = new Bank();
var create = new Entrance(() => FunRand.Exp(3), bank);
var operatorDesk = new Process("Оператор",
    () => FunRand.Unif(1, 3), 1, int.MaxValue);
var cashiers = new Cashiers(() => FunRand.Unif(2, 6), bank);

create.AddNext(operatorDesk, 1);
operatorDesk.AddNext(cashiers, 1);
cashiers.AddNext(operatorDesk, 1);

var model = new Model([create, operatorDesk, cashiers]);
model.Simulate(100000);
Console.WriteLine($"Відмовились від обслуговування = {bank.Failure}");

static class FunRand
{
    public static double Exp(double mean) =>
        -mean * Math.Log(1 - Random.Shared.NextDouble());

    public static double Unif(double min, double max) =>
        min + (max - min) * Random.Shared.NextDouble();
}

class Element(string name, Func<double> delay)
{
    private readonly List<(Element Element, double Probability)> next = [];

    protected string Name { get; } = name;
    protected Func<double> Delay { get; } = delay;
    protected int Quantity { get; private set; }

    public double Tcurr { get; set; }
    public double Tnext { get; protected set; }

    public void AddNext(Element element, double probability) =>
        next.Add((element, probability));

    protected virtual void GoNext()
    {
        double r = Random.Shared.NextDouble();
        foreach (var (element, probability) in next)
        {
            r -= probability;
            if (r < 0)
            {
                element.InAct();
                return;
            }
        }
    }

    public virtual void InAct() { }
    public virtual void OutAct() => Quantity++;
    public virtual void DoStatistics(double delta) { }
    public virtual void PrintResult(double time) { }
}

class Create(string name, Func<double> delay) : Element(name, delay)
{
    public override void OutAct()
    {
        base.OutAct();
        Tnext = Tcurr + Delay();
        GoNext();
    }
}

class Process : Element
{
    // Момент звільнення кожного каналу; double.MaxValue - канал вільний
    private readonly double[] channel;
    private readonly int maxQueue;
    private int queue, failure;
    private double meanQueue, meanLoad;

    public Process(string name, Func<double> delay,
        int channels, int maxQueue)
        : base(name, delay)
    {
        this.maxQueue = maxQueue;
        channel = new double[channels];
        Array.Fill(channel, double.MaxValue);
        Tnext = double.MaxValue;
    }

    private int Busy => channel.Count(t => t < double.MaxValue);

    private int FindChannel(double time) => Array.IndexOf(channel, time);

    private void Start(int i) => channel[i] = Tcurr + Delay();

    private void UpdateTnext() => Tnext = channel.Min();

    public override void InAct()
    {
        int i = FindChannel(double.MaxValue);
        if (i >= 0)
            Start(i);
        else if (queue < maxQueue)
            queue++;
        else
            failure++;
        UpdateTnext();
    }

    public override void OutAct()
    {
        base.OutAct();
        int i = FindChannel(Tcurr);
        channel[i] = double.MaxValue;
        if (queue > 0)
        {
            queue--;
            Start(i);
        }
        UpdateTnext();
        GoNext();
    }

    public override void DoStatistics(double delta)
    {
        meanQueue += queue * delta;
        meanLoad += Busy * delta;
    }

    public override void PrintResult(double time)
    {
        double refusal = (double)failure
            / (Quantity + Busy + queue + failure);
        Console.WriteLine($"{Name}: середня черга = {meanQueue / time:F3}"
            + $", завантаження = {meanLoad / time / channel.Length:F3}"
            + $", ймовірність відмови = {refusal:F3}");
    }
}

class Bank
{
    public int Clients { get; set; }
    public int Failure { get; set; }
}

class Entrance(Func<double> delay, Bank bank)
    : Create("Надходження", delay)
{
    protected override void GoNext()
    {
        if (bank.Clients > 15)
        {
            bank.Failure++;
        }
        else
        {
            bank.Clients++;
            base.GoNext();
        }
    }
}

class Cashiers(Func<double> delay, Bank bank)
    : Process("Касири", delay, 2, int.MaxValue)
{
    protected override void GoNext()
    {
        if (Random.Shared.NextDouble() < 0.2)
            base.GoNext();
        else
            bank.Clients--;
    }
}

class Model(List<Element> elements)
{
    private double tcurr;

    public void Simulate(double timeModeling)
    {
        while (tcurr < timeModeling)
        {
            double tnext = elements.Min(e => e.Tnext);

            foreach (var e in elements)
                e.DoStatistics(tnext - tcurr);

            tcurr = tnext;
            foreach (var e in elements)
                e.Tcurr = tcurr;

            foreach (var e in elements)
                if (e.Tnext == tcurr)
                    e.OutAct();
        }

        foreach (var e in elements)
            e.PrintResult(tcurr);
    }
}
