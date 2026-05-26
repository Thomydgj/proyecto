const apiInput = document.getElementById("apiBase");
const connectButton = document.getElementById("btnConnect");
const statusText = document.getElementById("statusText");

const axValue = document.getElementById("axValue");
const ayValue = document.getElementById("ayValue");
const azValue = document.getElementById("azValue");
const potValue = document.getElementById("potValue");

const buttonIndicator = document.getElementById("buttonIndicator");
const buttonLabel = document.getElementById("buttonLabel");
const scrollWrap = document.getElementById("scrollWrap");

const queryParams = new URLSearchParams(window.location.search);
const initialBase = queryParams.get("api") || localStorage.getItem("apiBase") || window.location.origin;

let apiBase = normalizeBase(initialBase);
apiInput.value = apiBase;

connectButton.addEventListener("click", () => {
    apiBase = normalizeBase(apiInput.value.trim() || window.location.origin);
    apiInput.value = apiBase;
    localStorage.setItem("apiBase", apiBase);
    statusText.textContent = "Reconectando...";
    fetchData();
});

function normalizeBase(value) {
    if (!value) {
        return window.location.origin;
    }

    let fixed = value.trim();
    while (fixed.endsWith("/")) {
        fixed = fixed.slice(0, -1);
    }
    return fixed;
}

function formatDouble(numberValue) {
    const value = Number(numberValue);
    if (!Number.isFinite(value)) {
        return "0.00";
    }
    return value.toFixed(2);
}

function clamp(value, min, max) {
    return Math.max(min, Math.min(max, value));
}

function setConnectedStatus(ok) {
    if (ok) {
        statusText.textContent = "Conectado";
        statusText.style.color = "#2f9e5b";
    } else {
        statusText.textContent = "Sin conexion";
        statusText.style.color = "#c7483d";
    }
}

function render(data) {
    axValue.textContent = formatDouble(data.ax);
    ayValue.textContent = formatDouble(data.ay);
    azValue.textContent = formatDouble(data.az);

    const pot = clamp(Number(data.pot) || 0, 0, 1023);
    potValue.textContent = String(pot);

    const pressed = Boolean(data.button);
    buttonIndicator.classList.toggle("on", pressed);
    buttonLabel.textContent = pressed ? "PRESIONADO" : "NO PRESIONADO";

    const maxScroll = Math.max(0, scrollWrap.scrollWidth - scrollWrap.clientWidth);
    scrollWrap.scrollLeft = Math.round((pot / 1023) * maxScroll);
}

async function fetchData() {
    try {
        const response = await fetch(apiBase + "/api/data", { cache: "no-store" });
        if (!response.ok) {
            throw new Error("HTTP " + response.status);
        }

        const data = await response.json();
        render(data);
        setConnectedStatus(true);
    } catch (error) {
        setConnectedStatus(false);
    }
}

fetchData();
setInterval(fetchData, 250);
