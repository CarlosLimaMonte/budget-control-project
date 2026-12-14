import { useState } from "react";
import { getWhatsappLinkStatus, requestWhatsappVerificationCode } from "../services/authService";

export default function WhatsAppPage() {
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
            <h1>Vincular WhatsApp</h1>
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
