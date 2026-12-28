namespace SimModel;

internal class Entrance(Func<double> delay, Bank bank)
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
