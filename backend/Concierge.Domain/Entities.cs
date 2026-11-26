namespace Concierge.Domain;

public class User
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public string Email { get; set; } = "";
    public string Name { get; set; } = "";
    public string? PasswordHash { get; set; }
    public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
    public UserPreference? Preference { get; set; }
    public List<Trip> Trips { get; set; } = new();
}

public class UserPreference
{
    public Guid UserId { get; set; }
    public User User { get; set; } = null!;
    public decimal? Budget { get; set; }
    public string AccommodationCategory { get; set; } = "Econômica";
    public string TransportPreference { get; set; } = "Ônibus";
    public string ActivityPreferences { get; set; } = "";
}

public class Trip
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid UserId { get; set; }
    public User User { get; set; } = null!;
    public string OriginCity { get; set; } = "";
    public string Destination { get; set; } = "";
    public DateOnly ArrivalDate { get; set; }
    public DateOnly ReturnDate { get; set; }
    public int StayDays { get; set; }
    public decimal? Budget { get; set; }
    public string AccommodationPreference { get; set; } = "Econômica";
    public string TransportPreference { get; set; } = "Ônibus";
    public string ActivityPreferences { get; set; } = "";
    public string? AdditionalNeeds { get; set; }
    public DateTime UpdatedAt { get; set; } = DateTime.UtcNow;
    public List<Commitment> Commitments { get; set; } = new();
    public List<TransportationOption> TransportationOptions { get; set; } = new();
    public List<Terminal> Terminals { get; set; } = new();
    public List<Accommodation> Accommodations { get; set; } = new();
    public Itinerary? Itinerary { get; set; }
}

public class Commitment
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid TripId { get; set; }
    public Trip Trip { get; set; } = null!;
    public string Title { get; set; } = "";
    public string Address { get; set; } = "";
    public DateTimeOffset StartsAt { get; set; }
    public int DurationMinutes { get; set; } = 60;
}

public class TransportationOption
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid TripId { get; set; }
    public Trip Trip { get; set; } = null!;
    public string Label { get; set; } = "";
    public string OriginTerminal { get; set; } = "";
    public string DestinationTerminal { get; set; } = "";
    public DateTimeOffset SuggestedDeparture { get; set; }
    public DateTimeOffset SuggestedArrival { get; set; }
    public decimal? EstimatedCost { get; set; }
    public bool IsDemo { get; set; } = true;
}

public class Terminal
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid TripId { get; set; }
    public Trip Trip { get; set; } = null!;
    public string Name { get; set; } = "";
    public string Address { get; set; } = "";
    public double DistanceKm { get; set; }
    public bool IsDemo { get; set; } = true;
}

public class Accommodation
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid TripId { get; set; }
    public Trip Trip { get; set; } = null!;
    public string Name { get; set; } = "";
    public string Address { get; set; } = "";
    public double DistanceToCommitmentKm { get; set; }
    public int EstimatedTravelMinutes { get; set; }
    public decimal? EstimatedNightlyCost { get; set; }
    public string Category { get; set; } = "Econômica";
    public bool IsDemo { get; set; } = true;
}

public class Itinerary
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid TripId { get; set; }
    public Trip Trip { get; set; } = null!;
    public DateTime GeneratedAt { get; set; } = DateTime.UtcNow;
    public List<ItineraryDay> Days { get; set; } = new();
}

public class ItineraryDay
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid ItineraryId { get; set; }
    public Itinerary Itinerary { get; set; } = null!;
    public DateOnly Date { get; set; }
    public List<ItineraryActivity> Activities { get; set; } = new();
}

public class ItineraryActivity
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid ItineraryDayId { get; set; }
    public ItineraryDay Day { get; set; } = null!;
    public string Title { get; set; } = "";
    public string Description { get; set; } = "";
    public DateTimeOffset StartsAt { get; set; }
    public DateTimeOffset EndsAt { get; set; }
    public string Category { get; set; } = "";
    public bool IsDemo { get; set; } = true;
}
