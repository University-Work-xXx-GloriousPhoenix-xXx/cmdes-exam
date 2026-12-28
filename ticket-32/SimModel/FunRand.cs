namespace SimModel;

internal static class FunRand
{
    public static double Exp(double mean) =>
        -mean * Math.Log(1 - Random.Shared.NextDouble());

    public static double Unif(double min, double max) =>
        min + (max - min) * Random.Shared.NextDouble();
}
