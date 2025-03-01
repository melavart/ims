function darkModeOn() {
    return (Number(localStorage.getItem("darkMode")) || 0) === 1;
}

function loadDarkMode() {
    if (darkModeOn()) {
        document.body.setAttribute("data-bs-theme", "dark");
    } else {
        document.body.setAttribute("data-bs-theme", "light");
    }
}

function toggleDarkMode() {
    localStorage.setItem("darkMode", (darkModeOn() ? 0 : 1).toString());
    loadDarkMode();
}

function DarkModeToggle({styleClasses}) {
    return (
        <button className={styleClasses} onClick={toggleDarkMode} onLoad={loadDarkMode}>
            Toggle dark mode
        </button>
    );
}

export default DarkModeToggle