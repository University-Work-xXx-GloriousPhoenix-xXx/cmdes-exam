namespace SimModel;

internal class Cashiers(Func<double> delay, Bank bank)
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
