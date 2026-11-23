using Concierge.Domain;
namespace Concierge.Application;
public record CommitmentInput(string Title, string Address, DateTimeOffset StartsAt, int DurationMinutes = 60);
public record CreateTripInput(string OriginCity, string Destination, DateOnly ArrivalDate, DateOnly ReturnDate, int StayDays, decimal? Budget, string AccommodationPreference, string TransportPreference, string ActivityPreferences, string? AdditionalNeeds, List<CommitmentInput> Commitments);
public record PlanActivity(DateTimeOffset StartsAt, DateTimeOffset EndsAt, string Title, string Description, string Category, bool IsDemo = true);
public record PlanDay(DateOnly Date, List<PlanActivity> Activities);
public record PlanResult(List<TransportationOption> Transportation, List<Terminal> Terminals, List<Accommodation> Accommodations, List<PlanDay> Days, string Notice);
public interface IPlanner { PlanResult Generate(Trip trip); }
public interface ITripRepository { Task<List<Trip>> ListAsync(Guid userId, CancellationToken ct); Task<Trip?> GetAsync(Guid userId, Guid id, CancellationToken ct); Task AddAsync(Trip trip, CancellationToken ct); Task DeleteAsync(Trip trip, CancellationToken ct); Task SaveAsync(CancellationToken ct); }
public interface ITokenIssuer { string Issue(User user); }
public interface IGoogleIdentityVerifier { Task<GoogleIdentity?> VerifyAsync(string idToken, CancellationToken ct); }
public record GoogleIdentity(string Subject, string Email, string Name, string? Picture);
