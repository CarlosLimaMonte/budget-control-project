import { useState } from "react";
import { login, register } from "../services/authService";
import "./LoginPage.css";

export default function LoginPage({ onLogin, onRegisterClick, hasAccount }) {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [notice, setNotice] = useState(null);
    const [pending, setPending] = useState(false);

    async function submit(event) {
        event.preventDefault();
        setPending(true);
        setNotice(null);
        try {
            if (hasAccount) {
                const data = await login(email, password);
                localStorage.setItem("token", data.token);
                onLogin();
            } else {
                await register(email, password);
                setPassword("");
                onRegisterClick();
                setNotice({ text: "Conta criada. Entre com seu e-mail e sua senha." });
            }
        } catch (error) {
            setNotice({ text: error.message, error: true });
        } finally {
            setPending(false);
        }
    }

    return (
        <main className="login-screen">
            <div className="brand"><span aria-hidden="true">▥</span> Budget Control</div>
            <section className="panel login-panel" aria-labelledby="login-title">
                <h1 id="login-title">{hasAccount ? "Entrar" : "Criar conta"}</h1>
                <form onSubmit={submit} className="stack">
                    <label>E-mail
                        <input type="email" autoComplete="email" required value={email} onChange={(event) => setEmail(event.target.value)} />
                    </label>
                    <label>Senha
                        <input type="password" autoComplete={hasAccount ? "current-password" : "new-password"} required
                            value={password} onChange={(event) => setPassword(event.target.value)} />
                    </label>
                    <button className="primary" type="submit" disabled={pending}>
                        {pending ? "Aguarde…" : hasAccount ? "Entrar" : "Cadastrar"}
                    </button>
                </form>
                {notice && <p role={notice.error ? "alert" : "status"} className={notice.error ? "error" : "muted"}>{notice.text}</p>}
                <button className="secondary" type="button" disabled={pending} onClick={() => {
                    setNotice(null);
                    setPassword("");
                    onRegisterClick();
                }}>
                    {hasAccount ? "Criar uma conta" : "Voltar para entrar"}
                </button>
            </section>
        </main>
    );
}
