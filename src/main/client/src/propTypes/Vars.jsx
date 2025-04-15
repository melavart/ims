import PropTypes from "prop-types";

const TypeVarDTO = {
    id: PropTypes.shape({itemId: PropTypes.number.isRequired, variableId: PropTypes.number.isRequired}).isRequired,
    value: PropTypes.any.isRequired
}

export {TypeVarDTO}