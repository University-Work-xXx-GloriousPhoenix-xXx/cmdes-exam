namespace SimModel;

internal class Model(List<Element> elements)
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
