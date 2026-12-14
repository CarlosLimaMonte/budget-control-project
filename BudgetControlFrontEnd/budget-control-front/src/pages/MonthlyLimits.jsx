import LimitUsage from "./LimitUsage";
import { useEffect, useState } from "react";
import { deleteLimit, getMonthlyLimits, saveLimit } from "../services/limitService";

export default function MonthlyLimits({ year, month, months, categories }) {
    const [limits, setLimits] = useState([]);
    const [editing, setEditing] = useState(null);
    const [reload, setReload] = useState(0);
    const [loaded, setLoaded] = useState(null);
    const [loadError, setLoadError] = useState("");
    const [formError, setFormError] = useState("");
    const [notice, setNotice] = useState("");
    const [busy, setBusy] = useState(false);
    const loading = loaded !== reload;
    const available = Object.entries(categories).filter(([category]) =>
        !limits.some((limit) => limit.category === category)
    );

    useEffect(() => {
        let active = true;
        getMonthlyLimits(year, month).then((result) => {
            if (!active) return;
            setLimits(result);
            setLoadError("");
        }).catch((error) => {
            if (active) setLoadError(error.message);
        }).finally(() => {
            if (active) setLoaded(reload);
        });
        return () => { active = false; };
    }, [year, month, reload]);

    async function save(event) {
        event.preventDefault();
        const form = event.currentTarget;
        const fields = new FormData(form);
        setBusy(true);
        setFormError("");
        setNotice("");
        try {
            await saveLimit(editing?.id, {
                category: editing?.category ?? fields.get("category"),
                year,
                month,
                limitAmount: Number(fields.get("amount"))
            });
            form.reset();
            setNotice(editing ? "Limite atualizado." : "Limite cadastrado.");
            setEditing(null);
            setReload((value) => value + 1);
        } catch (error) {
            setFormError(error.message);
        } finally {
            setBusy(false);
        }
    }

    async function remove(id) {
        setBusy(true);
        setFormError("");
        setNotice("");
        try {
            await deleteLimit(id);
            if (editing?.id === id) setEditing(null);
            setNotice("Limite excluído.");
            setReload((value) => value + 1);
        } catch (error) {
            setFormError(error.message);
        } finally {
            setBusy(false);
        }
    }

    return (
        <section id="limits" className="panel" aria-labelledby="limits-title">
            <div className="section-heading">
                <div className="stack">
                    <h2 id="limits-title">Limites mensais</h2>
                    <p className="muted">{months[month - 1]} de {year}</p>
                </div>
                <button className="secondary compact" type="button" disabled={busy || loading}
                    onClick={() => setReload((value) => value + 1)}>Atualizar limites</button>
            </div>
            {notice && <p role="status">{notice}</p>}
            {loading ? <p className="empty" role="status">Carregando limites…</p>
                : loadError ? <p className="error" role="alert">{loadError}</p>
                : limits.length === 0 ? <p className="empty">Nenhum limite cadastrado para este mês.</p>
                : <ul className="limit-cards">
                    {limits.map((limit) => {
                        const category = categories[limit.category] ?? limit.category;
                        return (
                            <li className="limit-card stack" key={limit.id}>
                                <h3>{category}</h3>
                                <LimitUsage limit={limit} />
                                <div className="transaction-actions">
                                    <button className="secondary compact" type="button" disabled={busy}
                                        aria-label={"Editar limite de " + category} onClick={() => {
                                            setEditing(limit);
                                            setFormError("");
                                        }}>Editar</button>
                                    <button className="delete-button compact" type="button" disabled={busy}
                                        aria-label={"Excluir limite de " + category}
                                        onClick={() => remove(limit.id)}>Excluir</button>
                                </div>
                            </li>
                        );
                    })}
                </ul>}

            {!loading && !loadError && (editing || available.length > 0) && (
                <form key={editing?.id ?? "new"} className="limit-form" onSubmit={save}>
                    <label>Categoria
                        <select name="category" required defaultValue={editing?.category ?? ""} disabled={busy || Boolean(editing)}>
                            {editing ? <option value={editing.category}>{categories[editing.category] ?? editing.category}</option>
                                : <>
                                    <option value="" disabled>Selecione</option>
                                    {available.map(([value, title]) => <option key={value} value={value}>{title}</option>)}
                                </>}
                        </select>
                    </label>
                    <label>Limite em reais
                        <input name="amount" type="number" min="0.01" step="0.01" required
                            defaultValue={editing?.limitAmount} readOnly={busy} />
                    </label>
                    <button className="primary" type="submit" disabled={busy}>{editing ? "Salvar limite" : "Adicionar limite"}</button>
                    {editing && <button className="secondary" type="button" disabled={busy} onClick={() => {
                        setEditing(null);
                        setFormError("");
                    }}>Cancelar</button>}
                </form>
            )}
            {formError && <p className="error" role="alert">{formError}</p>}
        </section>
    );
}
