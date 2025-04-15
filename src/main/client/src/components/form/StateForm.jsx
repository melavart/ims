import {FormState, StateFormContext} from "../../utils/forms.jsx";
import PropTypes from "prop-types";

function StateForm({children, action, asyncAction}) {
    const state = new FormState();

    async function executeAction(data) {
        if (action != null) {
            if (action({data, state})) {
                state.reset();
            }
        }

        if (asyncAction != null) {
            if (await asyncAction({data, state})) {
                state.reset();
            }
        }
    }

    return <StateFormContext.Provider value={state}>
        <form action={executeAction}>
            {children}
            {state.update()}
        </form>
    </StateFormContext.Provider>
}

StateForm.propTypes = {
    children: PropTypes.element.isRequired,
    action: PropTypes.func,
    asyncAction: PropTypes.func
}

export default StateForm;