import PropTypes from "prop-types";
import CustomButton from "./CustomButton.jsx";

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
    loadDarkMode();

    return (
        <button className={styleClasses} onClick={toggleDarkMode}>
            Toggle dark mode
        </button>
    );
}

DarkModeToggle.propTypes = {
    styleClasses: PropTypes.string.isRequired
};

export default DarkModeToggle