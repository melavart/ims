import PropTypes from "prop-types";

const CustomButton = ({text, icon, handleClick}) => {
    return (
        <div className="py-3 d-flex flex-column">
            <i className={`bi ${icon} mx-4`} style={{fontSize: "10vw"}}/>
            <button className="btn btn-outline-primary" onClick={handleClick}>
                {text}
            </button>
        </div>
    );
}

CustomButton.propTypes = {
    text: PropTypes.string.isRequired,
    icon: PropTypes.string.isRequired,
    handleClick: PropTypes.func.isRequired,
};

export default CustomButton;