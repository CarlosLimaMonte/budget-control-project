const API_URL = "http://localhost:8080";

export async function requestWhatsappVerificationCode(number) {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Entre novamente para vincular seu número.");

    const response = await fetch(`${API_URL}/auth/number`, {
        method: "POST",
        headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "text/plain"
        },
        body: number
    });
    if (response.status === 401 || response.status === 403) {
        throw new Error("Entre novamente para gerar o código.");
    }
    if (!response.ok) throw new Error("Não foi possível gerar o código.");

    const code = (await response.text()).trim();
    if (!/^\d{8}$/.test(code)) {
        throw new Error("O servidor não retornou um código de verificação válido.");
    }
    return code;
}

export async function getWhatsappLinkStatus() {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Entre novamente para verificar o vínculo.");

    const response = await fetch(`${API_URL}/auth/number/status`, {
        headers: { Authorization: `Bearer ${token}` },
        cache: "no-store"
    });
    if (response.status === 401 || response.status === 403) {
        throw new Error("Entre novamente para verificar o vínculo.");
    }
    if (!response.ok) {
        throw new Error("Não foi possível verificar o vínculo. Tente novamente.");
    }
    return response.json();
}

export async function login(email, password) {
    
    const response = await fetch(
        `${API_URL}/auth/login`,
        {
            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                email,
                password
            })
        }

        
    );

    if (!response.ok) {
        throw new Error("Email ou senha incorretos!")
    }

    return response.json();

}

export async function register(email, password) {

    const response = await fetch(
        `${API_URL}/auth/register`,
        {
            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                email,
                password
            })
        }

    );

    if(!response.ok){
        throw new Error("Erro ao fazer o cadastro!");
    }

    return response.json();
    
}
