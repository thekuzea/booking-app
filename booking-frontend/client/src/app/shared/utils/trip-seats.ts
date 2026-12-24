import { PassengerSeat, Trip } from '../models/trip.model';

export function availableSeatsCount(trip: Trip): number {
  return trip.passengers.filter(seat => seat.isAvailable).length;
}

export function seatGridColumnCount(trip: Trip): number {
  const configuredColumns = trip.plane?.numberOfColumns;
  if (configuredColumns && configuredColumns > 0) {
    return configuredColumns;
  }

  return Math.max(1, new Set(trip.passengers.map(seat => seat.column)).size);
}

export function seatsInPlaneOrder(trip: Trip): PassengerSeat[] {
  return [...trip.passengers]
    .sort((first, second) => first.row - second.row || first.column.localeCompare(second.column));
}
