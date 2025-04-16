import PropTypes from "prop-types";
import {HashLink as Link} from 'react-router-hash-link';

const HomeButton = ({text, icon, handleClick}) => {
    return (
        <Link className="d-flex flex-column text-center link-underline link-underline-opacity-0" to={handleClick}>
            <i className={`bi ${icon} text-auto-dark`} style={{fontSize: "125px", maxFontSize: "100%"}}/>
            <button className="btn btn-outline-primary w-100">
                {text}
            </button>
        </Link>
    );
}

HomeButton.propTypes = {
    text: PropTypes.string.isRequired,
    icon: PropTypes.string.isRequired,
    handleClick: PropTypes.string.isRequired,
};

export default HomeButton;