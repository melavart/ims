import PropTypes from "prop-types";
import {HashLink as Link} from 'react-router-hash-link';

const CustomButton = ({text, icon, handleClick}) => {
    return (
        <div className="py-3 d-flex flex-column">
            <i className={`bi ${icon} mx-4`} style={{fontSize: "10vw"}}/>
            <Link className="btn btn-outline-primary" to={handleClick}>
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