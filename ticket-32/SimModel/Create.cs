namespace SimModel;

internal class Create(string name, Func<double> delay)
    : Element(name, delay)
{
    public override void OutAct()
    {
        base.OutAct();
        Tnext = Tcurr + Delay();
        GoNext();
    }
}
