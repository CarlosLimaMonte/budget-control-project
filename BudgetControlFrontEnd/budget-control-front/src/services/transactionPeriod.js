export function getTransactionPeriod(year, month) {
    const numericYear = Number(year);
    const numericMonth = month === "" ? 1 : Number(month);
    if (!/^\d{4}$/.test(year) || numericYear < 2000 || numericYear > 2100 ||
        !Number.isInteger(numericMonth) || numericMonth < 1 || numericMonth > 12) {
        return null;
    }

    const endsNextYear = month === "" || numericMonth === 12;
    const start = `${numericYear}-${String(numericMonth).padStart(2, "0")}-01`;
    const end = endsNextYear
        ? `${numericYear + 1}-01-01`
        : `${numericYear}-${String(numericMonth + 1).padStart(2, "0")}-01`;
    return { start, end };
}
