import PropTypes from "prop-types";
import {HashLink as Link} from 'react-router-hash-link';

const CustomButton = ({text, icon, handleClick}) => {
    return (
        <div className="d-flex flex-column text-center">
            <i className={`bi ${icon}`} style={{fontSize: "125px", maxFontSize: "100%"}}/>
            <Link className="btn btn-outline-primary w-100" to={handleClick}>
                {text}
            </Link>
        </div>
    );
}

CustomButton.propTypes = {
    text: PropTypes.string.isRequired,
    icon: PropTypes.string.isRequired,
    handleClick: PropTypes.string.isRequired,
};

export default CustomButton;