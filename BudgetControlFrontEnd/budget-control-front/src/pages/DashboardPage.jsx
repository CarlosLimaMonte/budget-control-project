import { useEffect, useState } from "react";
import { createExpense, getExpenses, deleteExpense } from "../services/expenseService";
import { createIncome, getIncomes, deleteIncome } from "../services/incomeService";
import { getSummary } from "../services/summaryService";
import { getTransactionPeriod } from "../services/transactionPeriod";
import { getWhatsappLinkStatus, requestWhatsappVerificationCode } from "../services/authService";
import "./DashboardPage.css";

const currency = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const months = ["Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"];
const types = {
    expense: {
        categoryField: "categoryExpenses",
        categories: { FEIRA: "Feira", ESSENCIAL: "Essencial", LAZER: "Lazer", OUTROS: "Outros" },
        create: createExpense,
        remove: deleteExpense,
        singular: "despesa",
        plural: "Despesas"
    },
    income: {
        categoryField: "categoryIncomes",
        categories: { SALARIO: "Salário", RENDA_EXTRA: "Renda extra", OUTROS: "Outros" },
        create: createIncome,
        remove: deleteIncome,
        singular: "receita",
        plural: "Receitas"
    }
};

function WhatsAppLink() {
    const [code, setCode] = useState("");
    const [error, setError] = useState("");
    const [pending, setPending] = useState(false);
    const [requestedNumber, setRequestedNumber] = useState("");
    const [checking, setChecking] = useState(false);
    const [linkStatus, setLinkStatus] = useState("");
    const destination = import.meta.env.VITE_WHATSAPP_NUMBER || "15551795111";
    const command = "vincular " + code;

    async function generate(event) {
        event.preventDefault();
        const number = new FormData(event.currentTarget).get("whatsapp")
            .trim().replace(/[\s()-]/g, "").replace(/^\+/, "");
        setCode("");
        setLinkStatus("");
        if (!/^\d{12}$/.test(number)) {
            setError("Informe os 12 dígitos do número usado no WhatsApp, com código do país e DDD.");
            return;
        }
        setError("");
        setPending(true);
        try {
            setCode(await requestWhatsappVerificationCode(number));
            setRequestedNumber(number);
        } catch (failure) {
            setError(failure.message);
        } finally {
            setPending(false);
        }
    }

    async function checkLink() {
        setChecking(true);
        setError("");
        setLinkStatus("");
        try {
            const { whatsappNumber } = await getWhatsappLinkStatus();
            if (whatsappNumber === requestedNumber) {
                setCode("");
                setLinkStatus("WhatsApp vinculado com sucesso.");
            } else {
                setLinkStatus("Ainda aguardando o vínculo. Confira se enviou o código pelo número informado e tente novamente.");
            }
        } catch (failure) {
            setError(failure instanceof TypeError
                ? "Não foi possível verificar o vínculo. Tente novamente."
                : failure.message);
        } finally {
            setChecking(false);
        }
    }

    return (
        <section id="whatsapp" className="panel whatsapp-panel">
            <h2>Vincular WhatsApp</h2>
            <p className="muted">Vincule seu número para registrar despesas e receitas pela conversa.</p>
            <form className="stack" onSubmit={generate}>
                <label htmlFor="whatsapp-number">Seu número com código do país e DDD</label>
                <input id="whatsapp-number" name="whatsapp" type="tel" autoComplete="tel"
                    placeholder="+55 (81) 1234-5678" required disabled={pending || checking}
                    onChange={() => { setCode(""); setError(""); setLinkStatus(""); }} />
                <button className="secondary" type="submit" disabled={pending || checking}>
                    {pending ? "Gerando código…" : "Gerar código"}
                </button>
            </form>
            {error && <p role="alert" className="error">{error}</p>}
            {code && (
                <div className="command stack">
                    <code>{command}</code>
                    <p>Envie o comando pelo número informado em até 10 minutos.</p>
                    <a className="action primary" href={"https://wa.me/" + destination + "?text=" + encodeURIComponent(command)}
                        target="_blank" rel="noopener noreferrer">Abrir WhatsApp ↗</a>
                    <button className="secondary" type="button" onClick={checkLink} disabled={checking}>
                        {checking ? "Verificando vínculo…" : "Já enviei o código"}
                    </button>
                </div>
            )}
            <p role="status" className="muted">{linkStatus}</p>
        </section>
    );
}

export default function DashboardPage({ onLogout }) {
    const [kind, setKind] = useState("expense");
    const [items, setItems] = useState({ expense: [], income: [] });
    const [summary, setSummary] = useState(null);
    const [year, setYear] = useState(String(new Date().getFullYear()));
    const [month, setMonth] = useState("");
    const [revision, setRevision] = useState(0);
    const [loading, setLoading] = useState(true);
    const [listErrors, setListErrors] = useState({});
    const [summaryError, setSummaryError] = useState("");
    const [notice, setNotice] = useState(null);
    const [busy, setBusy] = useState(false);
    const selected = types[kind];
    const { start, end } = getTransactionPeriod(year, month) ?? {};

    useEffect(() => {
        if (!start || !end) return;
        let active = true;
        const period = { start, end };
        Promise.allSettled([getExpenses(period), getIncomes(period)]).then(([expenses, incomes]) => {
            if (!active) return;
            setItems({
                expense: expenses.status === "fulfilled" ? expenses.value : [],
                income: incomes.status === "fulfilled" ? incomes.value : []
            });
            setListErrors({
                expense: expenses.status === "rejected" ? expenses.reason.message : "",
                income: incomes.status === "rejected" ? incomes.reason.message : ""
            });
            setLoading(false);
        });
        return () => { active = false; };
    }, [start, end, revision]);

    useEffect(() => {
        if (!start || !end) return;
        let active = true;
        getSummary(year, month)
            .then((value) => { if (active) setSummary(value); })
            .catch((error) => { if (active) setSummaryError(error.message); });
        return () => { active = false; };
    }, [start, end, year, month, revision]);

    function clearPeriodResults() {
        setLoading(true);
        setSummary(null);
        setSummaryError("");
    }

    function refresh() {
        clearPeriodResults();
        setRevision((value) => value + 1);
    }

    async function save(event) {
        event.preventDefault();
        const form = event.currentTarget;
        const fields = new FormData(form);
        setBusy(true);
        setNotice(null);
        try {
            await selected.create({
                name: fields.get("name").trim(),
                value: Number(fields.get("value")),
                [selected.categoryField]: fields.get("category"),
                dateTime: fields.get("date")
            });
            form.reset();
            refresh();
            setNotice({ text: "Lançamento registrado." });
        } catch (error) {
            setNotice({ text: error.message, error: true });
        } finally {
            setBusy(false);
        }
    }

    async function remove(id) {
        setBusy(true);
        setNotice(null);
        try {
            await selected.remove(id);
            refresh();
            setNotice({ text: "Lançamento excluído." });
        } catch (error) {
            setNotice({ text: error.message, error: true });
        } finally {
            setBusy(false);
        }
    }

    return (
        <>
            <header className="topbar">
                <div className="shell topbar-inner">
                    <a className="brand" href="#overview"><span aria-hidden="true">▥</span> Budget Control</a>
                    <nav aria-label="Navegação do painel">
                        <a href="#transactions">Lançamentos</a>
                        <a href="#whatsapp">WhatsApp</a>
                        <button type="button" className="secondary compact" onClick={onLogout}>Sair</button>
                    </nav>
                </div>
            </header>

            <main className="shell dashboard" id="overview">
                <section aria-labelledby="overview-title">
                    <div className="section-heading">
                        <h1 id="overview-title">Visão geral</h1>
                        <div className="filters">
                            <label>Mês
                                <select value={month} onChange={(event) => {
                                    setMonth(event.target.value);
                                    clearPeriodResults();
                                }}>
                                    <option value="">Ano inteiro</option>
                                    {months.map((name, index) => <option key={name} value={index + 1}>{name}</option>)}
                                </select>
                            </label>
                            <label>Ano
                                <input type="number" min="2000" max="2100" value={year} onChange={(event) => {
                                    setYear(event.target.value);
                                    clearPeriodResults();
                                }} />
                            </label>
                        </div>
                    </div>
                    <div className="metrics">
                        {[
                            ["Saldo", summary?.balance, "balance"],
                            ["Receitas", summary?.totalIncome, "income"],
                            ["Despesas", summary?.totalExpense, "expense"]
                        ].map(([label, value, style]) => (
                            <div className={"panel metric " + style} key={label}>
                                <h2>{label}</h2>
                                <strong>{value == null ? "—" : currency.format(value)}</strong>
                            </div>
                        ))}
                    </div>
                    {summaryError && <p className="error" role="alert">{summaryError}</p>}
                </section>

                <div className="dashboard-grid">
                    <section id="transactions" className="panel">
                        <div className="section-heading">
                            <h2>Lançamentos</h2>
                            <button className="secondary compact" type="button" onClick={refresh} disabled={!start || loading || busy}>Atualizar</button>
                        </div>
                        <div className="segments" aria-label="Tipo de lançamento">
                            {Object.entries(types).map(([key, type]) => (
                                <button key={key} type="button" disabled={busy} aria-pressed={kind === key}
                                    onClick={() => { setKind(key); setNotice(null); }}>
                                    {type.plural}
                                </button>
                            ))}
                        </div>
                        {notice && <p role={notice.error ? "alert" : "status"} className={notice.error ? "error" : "muted"}>{notice.text}</p>}
                        {!start ? <p className="empty">Informe um ano entre 2000 e 2100.</p>
                            : loading ? <p role="status" className="empty">Carregando lançamentos…</p>
                            : listErrors[kind] ? <p role="alert" className="error">{listErrors[kind]}</p>
                            : items[kind].length === 0 ? <p className="empty">Nenhum lançamento neste período.</p>
                            : (
                                <ul className="transactions">
                                    {items[kind].map((item) => (
                                        <li key={item.id}>
                                            <div>
                                                <strong>{item.name}</strong>
                                                <small>{selected.categories[item[selected.categoryField]] || item[selected.categoryField]} · {item.dateTime.split("-").reverse().join("/")}</small>
                                            </div>
                                            <span className={kind}>{currency.format(item.value)}</span>
                                            <button className="delete-button compact" type="button" disabled={busy}
                                                aria-label={"Excluir " + item.name} onClick={() => remove(item.id)}>Excluir</button>
                                        </li>
                                    ))}
                                </ul>
                            )}
                    </section>

                    <aside className="stack">
                        <section className="panel">
                            <h2>Nova {selected.singular}</h2>
                            <form key={kind} className="stack" onSubmit={save}>
                                <label>Descrição<input name="name" required minLength={3} maxLength={100} /></label>
                                <label>Valor em reais<input name="value" type="number" min="0.01" max="999999.99" step="0.01" required /></label>
                                <label>Categoria
                                    <select name="category" defaultValue="OUTROS">
                                        {Object.entries(selected.categories).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                                    </select>
                                </label>
                                <label>Data<input name="date" type="date" required /></label>
                                <button className="primary" type="submit" disabled={busy}>Adicionar {selected.singular}</button>
                            </form>
                        </section>
                        <WhatsAppLink />
                    </aside>
                </div>
            </main>
        </>
    );
}
