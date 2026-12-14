const LIMIT_URL = "http://localhost:8080/limit";

async function requestLimit(path = "", method = "GET", body) {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Entre novamente para acessar os limites.");

    const headers = { Authorization: `Bearer ${token}` };
    if (body) headers["Content-Type"] = "application/json";

    const response = await fetch(LIMIT_URL + path, {
        method,
        headers,
        body: body ? JSON.stringify(body) : undefined
    });
    if (response.status === 401 || response.status === 403) {
        throw new Error("Entre novamente para acessar os limites.");
    }
    if (!response.ok) {
        const message = {
            GET: "Não foi possível carregar os limites.",
            POST: "Não foi possível criar o limite.",
            PUT: "Não foi possível atualizar o limite.",
            DELETE: "Não foi possível excluir o limite."
        }[method];
        throw new Error(message);
    }
    if (response.status !== 204) return response.json();
}

export async function getMonthlyLimits(year, month) {
    const query = new URLSearchParams({ year, month });
    const [limits, remaining] = await Promise.all([
        requestLimit(),
        requestLimit("/spending?" + query)
    ]);

    return limits.filter((limit) => limit.year === year && limit.month === month)
        .map((limit) => ({ ...limit, remainingAmount: remaining[limit.category] ?? null }));
}

export function saveLimit(id, limit) {
    return id == null ? requestLimit("", "POST", limit) : requestLimit("/" + id, "PUT", limit);
}

export function deleteLimit(id) {
    return requestLimit("/" + id, "DELETE");
}
