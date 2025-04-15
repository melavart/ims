import PropTypes from "prop-types";

const CollectionDTO = {
    id: PropTypes.number.isRequired,
    name: PropTypes.string.isRequired,
    type: PropTypes.number.isRequired,
    totalQuantity: PropTypes.number.isRequired,
    availableQuantity: PropTypes.number.isRequired,
    description: PropTypes.string,
    vendor: PropTypes.string,
    room: PropTypes.string,
    position: PropTypes.string,
    category: PropTypes.shape({id: PropTypes.number.isRequired, name: PropTypes.string.isRequired}).isRequired,
    project: PropTypes.shape({id: PropTypes.number.isRequired, name: PropTypes.string.isRequired})
}

const ItemDTO = {
    id: PropTypes.number.isRequired,
    itemCollection: PropTypes.shape(CollectionDTO).isRequired,
    condition: PropTypes.number.isRequired,
    status: PropTypes.number.isRequired
}

export {CollectionDTO, ItemDTO}