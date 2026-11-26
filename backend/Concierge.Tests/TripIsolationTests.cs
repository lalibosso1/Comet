using Concierge.Domain;
using Concierge.Infrastructure;
using Microsoft.EntityFrameworkCore;
using Xunit;

namespace Concierge.Tests;

public class TripIsolationTests
{
    [Fact]
    public async Task RepositoryNeverReturnsAnotherUsersTrip()
    {
        var options = new DbContextOptionsBuilder<ConciergeDbContext>()
            .UseInMemoryDatabase(Guid.NewGuid().ToString())
            .Options;
        await using var db = new ConciergeDbContext(options);
        var owner = new User { Email = "owner@example.com", Name = "Owner" };
        var other = new User { Email = "other@example.com", Name = "Other" };
        var trip = new Trip
        {
            UserId = owner.Id,
            OriginCity = "Campinas",
            Destination = "São Paulo",
            ArrivalDate = new DateOnly(2030, 11, 20),
            ReturnDate = new DateOnly(2030, 11, 21),
            StayDays = 2,
        };
        db.Users.AddRange(owner, other);
        db.Trips.Add(trip);
        await db.SaveChangesAsync();

        var repository = new EfTripRepository(db);
        Assert.Null(await repository.GetAsync(other.Id, trip.Id, CancellationToken.None));
        Assert.Empty(await repository.ListAsync(other.Id, CancellationToken.None));
        Assert.NotNull(await repository.GetAsync(owner.Id, trip.Id, CancellationToken.None));
    }
}
