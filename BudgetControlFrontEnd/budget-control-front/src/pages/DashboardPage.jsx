import LimitUsage from "./LimitUsage";
import { useEffect, useRef, useState } from "react";
import { createExpense, getExpenses, deleteExpense, updateExpense } from "../services/expenseService";
import { createIncome, getIncomes, deleteIncome, updateIncome } from "../services/incomeService";
import { getSummary } from "../services/summaryService";
import { getTransactionPeriod } from "../services/transactionPeriod";
import MonthlyLimits from "./MonthlyLimits";
import WhatsAppPage from "./WhatsAppPage";
import { getMonthlyLimits } from "../services/limitService";
import "./DashboardPage.css";

const currency = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const months = ["Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"];
const types = {
    expense: {
        categoryField: "categoryExpenses",
        categories: {
            MORADIA: "Moradia",
            MERCADO: "Mercado",
            ALIMENTACAO: "Alimentação fora",
            TRANSPORTE: "Transporte",
            SAUDE: "Saúde",
            EDUCACAO: "Educação",
            LAZER: "Lazer",
            COMPRAS: "Compras pessoais",
            OUTROS: "Outros"
        },
        create: createExpense,
        update: updateExpense,
        remove: deleteExpense,
        singular: "despesa",
        plural: "Despesas"
    },
    income: {
        categoryField: "categoryIncomes",
        categories: {
            SALARIO: "Salário",
            FREELA: "Trabalho extra",
            VENDAS: "Vendas",
            RENDIMENTOS: "Rendimentos",
            OUTROS: "Outros"
        },
        create: createIncome,
        update: updateIncome,
        remove: deleteIncome,
        singular: "receita",
        plural: "Receitas"
    }
};

export default function DashboardPage({ onLogout }) {
    const [hash, setHash] = useState(window.location.hash);
    const [route, period] = hash.split("/");
    const page = ["#limits", "#whatsapp"].includes(route) ? route : "#overview";
    const [year, setYear] = useState(String(new Date().getFullYear()));
    const [month, setMonth] = useState("");

    useEffect(() => {
        function navigate() {
            setHash(window.location.hash);
            window.scrollTo(0, 0);
        }
        window.addEventListener("hashchange", navigate);
        return () => window.removeEventListener("hashchange", navigate);
    }, []);

    return (
        <>
            <header className="topbar">
                <div className="shell topbar-inner">
                    <a className="brand" href="#overview"><span aria-hidden="true">▥</span> Budget Control</a>
                    <nav aria-label="Navegação do painel">
                        <a href="#overview" aria-current={page === "#overview" ? "page" : undefined}>Visão geral</a>
                        <a href="#limits" aria-current={page === "#limits" ? "page" : undefined}>Limites</a>
                        <a href="#whatsapp" aria-current={page === "#whatsapp" ? "page" : undefined}>WhatsApp</a>
                        <button type="button" className="secondary compact" onClick={onLogout}>Sair</button>
                    </nav>
                </div>
            </header>

            <main className="shell dashboard">
                {page === "#whatsapp" ? <WhatsAppPage />
                    : page === "#limits" ? <LimitsPage key={hash} period={period} year={year} month={month} />
                    : <Overview year={year} month={month} setYear={setYear} setMonth={setMonth} />}
            </main>
        </>
    );
}

function LimitsPage({ period, year, month }) {
    const [targetYear, targetMonth] = period?.split("-") ?? [];
    const valid = targetMonth && getTransactionPeriod(targetYear, targetMonth);
    const [y, setYear] = useState(valid ? targetYear : getTransactionPeriod(year, "") ? year : String(new Date().getFullYear()));
    const [m, setMonth] = useState(valid ? Number(targetMonth) : Number(month) || new Date().getMonth() + 1);
    return (
        <div>
            <div className="section-heading">
                <h1>Limites</h1>
                <div className="filters">
                    <label>Mês
                        <select value={m} onChange={(event) => setMonth(Number(event.target.value))}>
                            {months.map((name, index) => <option key={name} value={index + 1}>{name}</option>)}
                        </select>
                    </label>
                    <label>Ano
                        <input type="number" min="2000" max="2100" value={y} onChange={(event) => setYear(event.target.value)} />
                    </label>
                </div>
            </div>
            {getTransactionPeriod(y, m)
                ? <MonthlyLimits key={y + "-" + m} year={Number(y)} month={m} months={months}
                    categories={types.expense.categories} />
                : <p className="error">Informe um ano entre 2000 e 2100.</p>}
        </div>
    );
}

function Overview({ year, month, setYear, setMonth }) {
    const [kind, setKind] = useState("expense");
    const [typeFilter, setTypeFilter] = useState("");
    const [categoryFilter, setCategoryFilter] = useState("");
    const [editing, setEditing] = useState(null);
    const [formError, setFormError] = useState("");
    const nameInput = useRef(null);
    const [items, setItems] = useState({ expense: [], income: [] });
    const [summary, setSummary] = useState(null);
    const [revision, setRevision] = useState(0);
    const [loading, setLoading] = useState(true);
    const [listErrors, setListErrors] = useState({});
    const [summaryError, setSummaryError] = useState("");
    const [notice, setNotice] = useState(null);
    const [busy, setBusy] = useState(false);
    const selected = types[editing?.type ?? kind];
    const { start, end } = getTransactionPeriod(year, month) ?? {};
    const visibleTypes = typeFilter ? [typeFilter] : Object.keys(types);
    const categories = Object.assign({}, ...visibleTypes.map((type) => types[type].categories));
    const transactions = visibleTypes.flatMap((type) => items[type].map((item) => ({
        ...item,
        type,
        category: item[types[type].categoryField]
    }))).filter((item) => !categoryFilter || item.category === categoryFilter)
        .sort((first, second) => second.dateTime.localeCompare(first.dateTime) || second.id - first.id);

    useEffect(() => {
        if (editing) nameInput.current?.focus();
    }, [editing]);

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
        const payload = {
            name: fields.get("name").trim(),
            value: Number(fields.get("value")),
            [selected.categoryField]: fields.get("category"),
            dateTime: fields.get("date")
        };
        if (payload.name.length < 3) {
            setFormError("Informe uma descrição com pelo menos 3 caracteres.");
            return;
        }
        setBusy(true);
        setNotice(null);
        setFormError("");
        try {
            if (editing) {
                await selected.update(editing.id, payload);
                setEditing(null);
            } else {
                await selected.create(payload);
            }
            form.reset();
            refresh();
            setNotice({ expense: payload.categoryExpenses ? payload : null, text: editing ? "Lançamento atualizado." : "Lançamento registrado." });
        } catch (error) {
            setFormError(error.message);
        } finally {
            setBusy(false);
        }
    }

    async function remove(item) {
        setBusy(true);
        setNotice(null);
        try {
            await types[item.type].remove(item.id);
            if (editing?.type === item.type && editing.id === item.id) {
                setEditing(null);
                setFormError("");
            }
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
                        <h2>Extrato</h2>
                        <button className="secondary compact" type="button" onClick={refresh} disabled={!start || loading || busy}>Atualizar</button>
                    </div>
                    <div className="statement-filters">
                        <label>Tipo
                            <select value={typeFilter} onChange={(event) => {
                                setTypeFilter(event.target.value);
                                setCategoryFilter("");
                            }}>
                                <option value="">Todos os tipos</option>
                                {Object.entries(types).map(([key, type]) => (
                                    <option key={key} value={key}>{type.plural}</option>
                                ))}
                            </select>
                        </label>
                        <label>Categoria
                            <select value={categoryFilter} onChange={(event) => setCategoryFilter(event.target.value)}>
                                <option value="">Todas as categorias</option>
                                {Object.entries(categories).map(([value, label]) => (
                                    <option key={value} value={value}>{label}</option>
                                ))}
                            </select>
                        </label>
                    </div>
                    {notice && !notice.expense && <p role={notice.error ? "alert" : "status"} className={notice.error ? "error" : "muted"}>{notice.text}</p>}
                    {start && !loading && visibleTypes.map((type) => listErrors[type] && (
                        <p key={type} role="alert" className="error">{types[type].plural}: {listErrors[type]}</p>
                    ))}
                    {!start ? <p className="empty">Informe um ano entre 2000 e 2100.</p>
                        : loading ? <p role="status" className="empty">Carregando lançamentos…</p>
                        : transactions.length === 0
                            ? !visibleTypes.some((type) => listErrors[type]) && (
                                <p className="empty">{typeFilter || categoryFilter
                                    ? "Nenhum lançamento com os filtros selecionados."
                                    : "Nenhum lançamento neste período."}</p>
                            )
                        : (
                            <ul className="transactions">
                                {transactions.map((item) => (
                                    <li key={item.type + "-" + item.id}>
                                        <div>
                                            <strong>{item.name}</strong>
                                            <small>{item.type === "income" ? "Receita" : "Despesa"} · {categories[item.category] || item.category} · {item.dateTime.split("-").reverse().join("/")}</small>
                                        </div>
                                        <span className={item.type}>{currency.format(item.value)}</span>
                                        <div className="transaction-actions">
                                            <button className="secondary compact" type="button" disabled={busy}
                                                aria-label={"Editar " + item.name} onClick={() => {
                                                    setEditing(item);
                                                    setNotice(null);
                                                    setFormError("");
                                                }}>Editar</button>
                                            <button className="delete-button compact" type="button" disabled={busy}
                                                aria-label={"Excluir " + item.name} onClick={() => remove(item)}>Excluir</button>
                                        </div>
                                    </li>
                                ))}
                            </ul>
                        )}
                </section>

                <aside className="stack">
                    <section className="panel">
                        <h2>{editing ? "Editar " + selected.singular : "Novo lançamento"}</h2>
                        <form key={editing ? editing.type + "-" + editing.id : kind} className="stack" onSubmit={save}>
                            {!editing && <label>Tipo
                                <select value={kind} disabled={busy} onChange={(event) => {
                                    setKind(event.target.value);
                                    setNotice(null);
                                    setFormError("");
                                }}>
                                    <option value="expense">Despesa</option>
                                    <option value="income">Receita</option>
                                </select>
                            </label>}
                            <label>Descrição<input ref={nameInput} name="name" required minLength={3} maxLength={100}
                                defaultValue={editing?.name} readOnly={busy} /></label>
                            <label>Valor em reais<input name="value" type="number" min="0.01" max="999999.99" step="0.01" required
                                defaultValue={editing?.value} readOnly={busy} /></label>
                            <label>Categoria
                                <select name="category" defaultValue={editing?.category ?? "OUTROS"} disabled={busy}>
                                    {Object.entries(selected.categories).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                                </select>
                            </label>
                            <label>Data<input name="date" type="date" required defaultValue={editing?.dateTime} readOnly={busy} /></label>
                            {formError && <p role="alert" className="error">{formError}</p>}
                            <button className="primary" type="submit" disabled={busy}>
                                {editing ? "Salvar alterações" : "Adicionar " + selected.singular}
                            </button>
                            {editing && <button type="button" className="secondary" disabled={busy} onClick={() => {
                                setEditing(null);
                                setFormError("");
                            }}>Cancelar</button>}
                        </form>
                        {notice?.expense && <ExpenseFeedback expense={notice.expense} text={notice.text} />}
                    </section>
                </aside>
            </div>
        </>
    );
}

function ExpenseFeedback({ expense, text }) {
    const [year, month] = expense.dateTime.split("-").map(Number);
    const category = expense.categoryExpenses;
    const [result, setResult] = useState(null);

    useEffect(() => {
        let active = true;
        getMonthlyLimits(year, month).then((limits) => {
            if (active) setResult({ limit: limits.find((item) => item.category === category) });
        }).catch(() => {
            if (active) setResult({ failed: true });
        });
        return () => { active = false; };
    }, [year, month, category]);

    return (
        <div className="expense-feedback stack" role="status">
            <strong>{text} {currency.format(expense.value)}</strong>
            <span>{types.expense.categories[category]} · {months[month - 1]} de {year}</span>
            {!result ? <span>Consultando limite…</span>
                : result.failed ? <span>Não foi possível consultar o limite.</span>
                : !result.limit ? <span>Sem limite para esta categoria no mês.</span>
                : <LimitUsage limit={result.limit} />}
            <a href={"#limits/" + expense.dateTime.slice(0, 7)}>Ver limites do mês →</a>
        </div>
    );
}
