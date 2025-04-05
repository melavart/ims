
export function restructureDates(date) {
    if (!date) return "N/A";
    date = String(date);

    if (date.length == 8) {
        const year = date.slice(0,4);
        const month = date.slice(4,6);
        const day = date.slice(6,8);
        return `${day}/${month}/${year}`;
    } 
    return date;
}