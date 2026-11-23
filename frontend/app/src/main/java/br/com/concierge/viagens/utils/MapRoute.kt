package br.com.concierge.viagens.utils

import android.net.Uri
import br.com.concierge.viagens.models.TripDto

fun tripRouteUri(trip: TripDto): Uri {
    val terminal = trip.transportation?.firstOrNull()?.get("destinationTerminal")?.toString() ?: trip.destination
    val accommodation = trip.accommodations?.firstOrNull()?.address ?: trip.destination
    val commitment = trip.commitments?.firstOrNull()?.address ?: trip.destination
    return Uri.parse("https://www.google.com/maps/dir/").buildUpon()
        .appendQueryParameter("api", "1")
        .appendQueryParameter("origin", terminal)
        .appendQueryParameter("destination", commitment)
        .appendQueryParameter("waypoints", accommodation)
        .build()
}
