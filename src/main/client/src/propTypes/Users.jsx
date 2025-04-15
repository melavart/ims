import PropTypes from "prop-types";

const UserDTO = {
    id: PropTypes.number.isRequired,
    role: PropTypes.number.isRequired,
    firstName: PropTypes.string.isRequired,
    lastName: PropTypes.string.isRequired,
    email: PropTypes.string.isRequired,
    universityId: PropTypes.string.isRequired
}

export {UserDTO};