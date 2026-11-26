using Concierge.Domain;

namespace Concierge.Application;

public sealed class RuleBasedPlanner : IPlanner
{
    public PlanResult Generate(Trip trip)
    {
        if (
            trip.ReturnDate < trip.ArrivalDate
            || trip.StayDays is < 1 or > 30
            || trip.ReturnDate.DayNumber - trip.ArrivalDate.DayNumber + 1 != trip.StayDays
        )
            throw new ArgumentException("Período de viagem inválido.");
        if (
            trip.Commitments.Any(c =>
                DateOnly.FromDateTime(c.StartsAt.DateTime) < trip.ArrivalDate
                || DateOnly.FromDateTime(c.StartsAt.DateTime) > trip.ReturnDate
            )
        )
            throw new ArgumentException(
                "Todos os compromissos devem estar dentro do período da viagem."
            );
        var orderedCommitments = trip.Commitments.OrderBy(c => c.StartsAt).ToList();
        if (
            orderedCommitments.Any(c => c.DurationMinutes is < 1 or > 1440)
            || orderedCommitments
                .Zip(
                    orderedCommitments.Skip(1),
                    (a, b) => a.StartsAt.AddMinutes(a.DurationMinutes) > b.StartsAt
                )
                .Any(overlap => overlap)
        )
            throw new ArgumentException(
                "Os compromissos devem ter duração válida e não podem se sobrepor."
            );
        var first = trip.Commitments.OrderBy(c => c.StartsAt).FirstOrDefault();
        var terminal = new Terminal
        {
            TripId = trip.Id,
            Name = $"Terminal rodoviário de {trip.Destination}",
            Address = $"Centro, {trip.Destination}",
            DistanceKm = 4.2,
        };
        var stay = new Accommodation
        {
            TripId = trip.Id,
            Name = $"Hospedagem demonstrativa · {trip.AccommodationPreference}",
            Address = $"Região central, {trip.Destination}",
            DistanceToCommitmentKm = 2.1,
            EstimatedTravelMinutes = 15,
            EstimatedNightlyCost = trip.Budget.HasValue
                ? Math.Round(trip.Budget.Value / Math.Max(trip.StayDays, 1) * .35m, 2)
                : null,
            Category = trip.AccommodationPreference,
        };
        var transport = new TransportationOption
        {
            TripId = trip.Id,
            Label = "Ônibus intermunicipal (estimativa demonstrativa)",
            OriginTerminal = $"Rodoviária de {trip.OriginCity}",
            DestinationTerminal = terminal.Name,
            SuggestedDeparture =
                first?.StartsAt.AddHours(-8)
                ?? trip.ArrivalDate.ToDateTime(
                    TimeOnly.FromTimeSpan(TimeSpan.FromHours(9)),
                    DateTimeKind.Local
                ),
            SuggestedArrival =
                first?.StartsAt.AddHours(-3)
                ?? trip.ArrivalDate.ToDateTime(
                    TimeOnly.FromTimeSpan(TimeSpan.FromHours(14)),
                    DateTimeKind.Local
                ),
            EstimatedCost = trip.Budget.HasValue ? Math.Round(trip.Budget.Value * .25m, 2) : null,
        };
        var days = new List<PlanDay>();
        for (var date = trip.ArrivalDate; date <= trip.ReturnDate; date = date.AddDays(1))
        {
            var items = new List<PlanActivity>();
            var localCommitments = trip
                .Commitments.Where(c => DateOnly.FromDateTime(c.StartsAt.DateTime) == date)
                .OrderBy(c => c.StartsAt)
                .ToList();
            var cursor = date.ToDateTime(new TimeOnly(9, 0), DateTimeKind.Local);
            foreach (var c in localCommitments)
            {
                var before = c.StartsAt.LocalDateTime.AddMinutes(-45);
                if (cursor < before)
                    items.Add(
                        new(
                            cursor,
                            before,
                            "Tempo livre próximo",
                            "Intervalo planejado com margem para deslocamento até o compromisso.",
                            "Livre"
                        )
                    );
                items.Add(
                    new(
                        c.StartsAt,
                        c.StartsAt.AddMinutes(c.DurationMinutes),
                        c.Title,
                        c.Address,
                        "Compromisso",
                        false
                    )
                );
                cursor = c.StartsAt.LocalDateTime.AddMinutes(c.DurationMinutes + 30);
            }
            var finish = date.ToDateTime(new TimeOnly(20, 0), DateTimeKind.Local);
            if (cursor < finish)
                items.Add(
                    new(
                        cursor,
                        finish,
                        string.IsNullOrWhiteSpace(trip.ActivityPreferences)
                            ? "Explorar a região central"
                            : $"Atividade: {trip.ActivityPreferences}",
                        "Sugestão demonstrativa; confirme horários e deslocamento antes de sair.",
                        "Atividade"
                    )
                );
            days.Add(new(date, items));
        }
        return new(
            new List<TransportationOption> { transport },
            new List<Terminal> { terminal },
            new List<Accommodation> { stay },
            days,
            "Terminais, hospedagem, custos, distâncias e atividades são demonstrativos; não representam disponibilidade ou reserva confirmada."
        );
    }
}
