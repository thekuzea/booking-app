export function localDateTimeInZoneToIso(value: string, timeZone: string): string {
  const [datePart, timePart] = value.split('T');
  const [year, month, day] = datePart.split('-').map(Number);
  const [hour, minute] = timePart.split(':').map(Number);
  const desiredUtc = Date.UTC(year, month - 1, day, hour, minute);
  const formatter = new Intl.DateTimeFormat('en-CA', {
    timeZone,
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hourCycle: 'h23'
  });

  let timestamp = desiredUtc;
  for (let attempt = 0; attempt < 2; attempt++) {
    const parts = Object.fromEntries(
      formatter.formatToParts(new Date(timestamp))
        .filter(part => part.type !== 'literal')
        .map(part => [part.type, Number(part.value)])
    );
    const representedUtc = Date.UTC(
      parts['year'], parts['month'] - 1, parts['day'], parts['hour'], parts['minute']
    );
    timestamp += desiredUtc - representedUtc;
  }

  return new Date(timestamp).toISOString();
}

export function localDateRangeInZoneToIso(
  date: string,
  timeZone: string
): { start: string; endExclusive: string } {
  const [year, month, day] = date.split('-').map(Number);
  const nextDate = new Date(Date.UTC(year, month - 1, day + 1)).toISOString().slice(0, 10);
  return {
    start: localDateTimeInZoneToIso(`${date}T00:00`, timeZone),
    endExclusive: localDateTimeInZoneToIso(`${nextDate}T00:00`, timeZone)
  };
}
