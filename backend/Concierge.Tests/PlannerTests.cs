using Concierge.Application;
using Concierge.Domain;
using Xunit;

namespace Concierge.Tests;

public class PlannerTests
{
    [Fact]
    public void PlannerKeepsCommitmentsAndCreatesDailyPlan()
    {
        var date = DateOnly.FromDateTime(DateTime.Today.AddDays(5));
        var trip = new Trip
        {
            OriginCity = "Campinas",
            Destination = "São Paulo",
            ArrivalDate = date,
            ReturnDate = date.AddDays(2),
            StayDays = 3,
            Commitments = new List<Commitment>
            {
                new Commitment
                {
                    Title = "Reunião",
                    Address = "Av. Paulista",
                    StartsAt = new DateTimeOffset(
                        date.ToDateTime(new TimeOnly(10, 0)),
                        TimeSpan.FromHours(-3)
                    ),
                },
            },
        };
        var result = new RuleBasedPlanner().Generate(trip);
        Assert.Equal(3, result.Days.Count);
        Assert.Contains(
            result.Days[0].Activities,
            x => x.Category == "Compromisso" && x.Title == "Reunião"
        );
        Assert.True(result.Days[0].Activities.Count > 1);
        Assert.All(result.Accommodations, x => Assert.True(x.IsDemo));
    }

    [Fact]
    public void RejectsCommitmentOutsideTrip()
    {
        var trip = new Trip
        {
            ArrivalDate = DateOnly.FromDateTime(DateTime.Today.AddDays(1)),
            ReturnDate = DateOnly.FromDateTime(DateTime.Today.AddDays(2)),
            StayDays = 2,
            Commitments = new List<Commitment>
            {
                new Commitment { StartsAt = DateTimeOffset.Now.AddDays(10) },
            },
        };
        Assert.Throws<ArgumentException>(() => new RuleBasedPlanner().Generate(trip));
    }

    [Fact]
    public void RejectsOverlappingCommitments()
    {
        var date = DateOnly.FromDateTime(DateTime.Today.AddDays(5));
        var start = new DateTimeOffset(
            date.ToDateTime(new TimeOnly(10, 0)),
            TimeSpan.FromHours(-3)
        );
        var trip = new Trip
        {
            ArrivalDate = date,
            ReturnDate = date,
            StayDays = 1,
            Commitments = new List<Commitment>
            {
                new Commitment { StartsAt = start, DurationMinutes = 90 },
                new Commitment { StartsAt = start.AddMinutes(60), DurationMinutes = 30 },
            },
        };
        Assert.Throws<ArgumentException>(() => new RuleBasedPlanner().Generate(trip));
    }
}
