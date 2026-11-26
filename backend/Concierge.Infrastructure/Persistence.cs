using Concierge.Application;
using Concierge.Domain;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Design;

namespace Concierge.Infrastructure;

public class ConciergeDbContext : DbContext
{
    public ConciergeDbContext(DbContextOptions<ConciergeDbContext> options)
        : base(options) { }

    public DbSet<User> Users => Set<User>();
    public DbSet<UserPreference> Preferences => Set<UserPreference>();
    public DbSet<Trip> Trips => Set<Trip>();
    public DbSet<Commitment> Commitments => Set<Commitment>();
    public DbSet<TransportationOption> Transportation => Set<TransportationOption>();
    public DbSet<Terminal> Terminals => Set<Terminal>();
    public DbSet<Accommodation> Accommodations => Set<Accommodation>();
    public DbSet<Itinerary> Itineraries => Set<Itinerary>();
    public DbSet<ItineraryDay> ItineraryDays => Set<ItineraryDay>();
    public DbSet<ItineraryActivity> Activities => Set<ItineraryActivity>();

    protected override void OnModelCreating(ModelBuilder b)
    {
        b.Entity<User>().HasIndex(x => x.Email).IsUnique();
        b.Entity<UserPreference>().HasKey(x => x.UserId);
        b.Entity<User>()
            .HasOne(x => x.Preference)
            .WithOne(x => x.User)
            .HasForeignKey<UserPreference>(x => x.UserId);
        b.Entity<Trip>()
            .HasMany(x => x.Commitments)
            .WithOne(x => x.Trip)
            .OnDelete(DeleteBehavior.Cascade);
        b.Entity<Trip>()
            .HasOne(x => x.Itinerary)
            .WithOne(x => x.Trip)
            .HasForeignKey<Itinerary>(x => x.TripId)
            .OnDelete(DeleteBehavior.Cascade);
        b.Entity<ItineraryDay>()
            .HasMany(x => x.Activities)
            .WithOne(x => x.Day)
            .OnDelete(DeleteBehavior.Cascade);
        b.Entity<Trip>().Property(x => x.Budget).HasPrecision(12, 2);
        b.Entity<Accommodation>().Property(x => x.EstimatedNightlyCost).HasPrecision(12, 2);
        b.Entity<TransportationOption>().Property(x => x.EstimatedCost).HasPrecision(12, 2);
    }
}

public class ConciergeDesignTimeFactory : IDesignTimeDbContextFactory<ConciergeDbContext>
{
    public ConciergeDbContext CreateDbContext(string[] args)
    {
        var options = new DbContextOptionsBuilder<ConciergeDbContext>();
        var connection =
            Environment.GetEnvironmentVariable("ConnectionStrings__Default")
            ?? throw new InvalidOperationException(
                "Set ConnectionStrings__Default before running EF commands."
            );
        options.UseNpgsql(connection);
        return new ConciergeDbContext(options.Options);
    }
}

public class EfTripRepository : ITripRepository
{
    private readonly ConciergeDbContext db;

    public EfTripRepository(ConciergeDbContext db)
    {
        this.db = db;
    }

    public Task<List<Trip>> ListAsync(Guid userId, CancellationToken ct) =>
        db
            .Trips.Where(x => x.UserId == userId)
            .Include(x => x.Commitments)
            .Include(x => x.TransportationOptions)
            .Include(x => x.Terminals)
            .Include(x => x.Accommodations)
            .Include(x => x.Itinerary)!
                .ThenInclude(x => x!.Days)
                    .ThenInclude(x => x.Activities)
            .OrderBy(x => x.ArrivalDate)
            .ToListAsync(ct);

    public Task<Trip?> GetAsync(Guid userId, Guid id, CancellationToken ct) =>
        db
            .Trips.Where(x => x.UserId == userId && x.Id == id)
            .Include(x => x.Commitments)
            .Include(x => x.TransportationOptions)
            .Include(x => x.Terminals)
            .Include(x => x.Accommodations)
            .Include(x => x.Itinerary)!
                .ThenInclude(x => x!.Days)
                    .ThenInclude(x => x.Activities)
            .FirstOrDefaultAsync(ct);

    public Task AddAsync(Trip t, CancellationToken ct) => db.Trips.AddAsync(t, ct).AsTask();

    public Task DeleteAsync(Trip t, CancellationToken ct)
    {
        db.Trips.Remove(t);
        return Task.CompletedTask;
    }

    public Task SaveAsync(CancellationToken ct) => db.SaveChangesAsync(ct);
}
