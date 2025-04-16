import PropTypes from "prop-types";
import {useState} from "react";
import ToolTip from "./ToolTip.jsx";

function darkModeOn() {
    return (Number(localStorage.getItem("darkMode")) || 0) === 1;
}

function loadDarkMode() {
    if (darkModeOn()) {
        document.body.style.backgroundColor = "#343a40";
        document.body.setAttribute("data-bs-theme", "dark");
    } else {
        document.body.style.backgroundColor = "white";
        document.body.setAttribute("data-bs-theme", "light");
    }
}

function toggleDarkMode() {
    localStorage.setItem("darkMode", (darkModeOn() ? 0 : 1).toString());
    loadDarkMode();
}

function DarkModeToggle({styleClasses, smallButton = false}) {
    const [rerender, setRerender] = useState(0);
    loadDarkMode();

    if (smallButton) {
        if (darkModeOn()) {
            return <button className={styleClasses} onClick={() => {
                toggleDarkMode();
                setRerender(rerender + 1);
            }}>
                <i className="bi bi-moon-stars-fill"></i>
            </button>;
        } else {
            return <button className={styleClasses} onClick={() => {
                toggleDarkMode();
                setRerender(rerender + 1);
            }}>
                <i className="bi bi-sun-fill"></i>
            </button>;
        }
    }

    return (
        <button className={styleClasses} onClick={() => {
            toggleDarkMode();
            setRerender(rerender + 1);
        }}>
            {darkModeOn() ? <i className="bi bi-moon-stars-fill me-2"></i> : <i className="bi bi-sun-fill me-2"></i>}
            Toggle dark mode
        </button>
    );
}

DarkModeToggle.propTypes = {
    styleClasses: PropTypes.string.isRequired,
    smallButton: PropTypes.bool
};

export default DarkModeToggle