const API_URL = "http://localhost:8080";

export async function linkWhatsappNumber(number) {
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
    if (!response.ok) throw new Error("Não foi possível vincular o número.");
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
