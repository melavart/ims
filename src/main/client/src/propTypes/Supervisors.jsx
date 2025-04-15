import PropTypes from "prop-types";

const SupervisorDTO = {
    guestId: PropTypes.number.isRequired,
    employeeId: PropTypes.number.isRequired,
    status: PropTypes.number.isRequired,
    requestDate: PropTypes.number.isRequired,
    responseDate: PropTypes.number.isRequired
}

export {SupervisorDTO};