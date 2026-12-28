namespace SimModel;

internal class Element(string name, Func<double> delay)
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
