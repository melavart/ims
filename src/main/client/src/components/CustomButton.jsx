
import PropTypes from "prop-types";


const CustomButton = ({text, icon,  handleClick}) => {
    return(
        <div className="rounded-3 py-6 ms-3 d-flex align-items-center flex-column">
        <i className={icon} style={{ color: "#30665B", fontSize: "10vw"}}/>
        <button
          className="rounded-3 fw-semibold border border-success mt-6 px-10 py-2 "
          style={{ color: "#30665B", backgroundColor: "#DAFCF5",  border: "#30665B"}}
          onClick={handleClick}
        >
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