namespace SimModel;

internal class Process : Element
{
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
