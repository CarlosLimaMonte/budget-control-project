const currency = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

export default function LimitUsage({ limit }) {
    const { limitAmount, remainingAmount } = limit;
    if (remainingAmount == null || limitAmount <= 0) return <span>Consumo indisponível.</span>;

    const limitCents = Math.round(limitAmount * 100);
    const spentCents = limitCents - Math.round(remainingAmount * 100);
    const percent = (spentCents / limitCents) * 100;
    const label = remainingAmount < 0 ? "Excedido em " + currency.format(-remainingAmount)
        : remainingAmount === 0 ? "Limite atingido"
        : "Disponível " + currency.format(remainingAmount);

    return (
        <div className="limit-usage" data-full={remainingAmount <= 0}>
            <div>
                <span>{currency.format(spentCents / 100)} de {currency.format(limitAmount)}</span>
                <strong>{percent.toLocaleString("pt-BR", { maximumFractionDigits: 1 })}%</strong>
            </div>
            <progress aria-label="Consumo do limite mensal" max="100" value={Math.min(100, Math.max(0, percent))} />
            <strong>{label}</strong>
        </div>
    );
}
