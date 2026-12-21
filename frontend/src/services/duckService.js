
const API_BASE_URL = "http://localhost:9090/api/v1/ducks";

const handleResponse = async (response) => {
    if (!response.ok) {
        let message = "Something went wrong";

        try {
            const error = await response.json();
            message = error.message || message;
        } catch {
            // Keep default error message
        }

        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
};

export const getDucks = async () => {
    const response = await fetch(API_BASE_URL);
    return handleResponse(response);
};

export const addDuck = async (duck) => {
    const response = await fetch(API_BASE_URL, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(duck)
    });

    return handleResponse(response);
};

export const updateDuck = async (id, duck) => {
    const response = await fetch(`${API_BASE_URL}/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(duck)
    });

    return handleResponse(response);
};

export const deleteDuck = async (id) => {
    const response = await fetch(`${API_BASE_URL}/${id}`, {
        method: "DELETE"
    });

    return handleResponse(response);
};
