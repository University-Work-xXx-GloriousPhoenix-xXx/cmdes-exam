using System.Text;
using SimModel;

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
