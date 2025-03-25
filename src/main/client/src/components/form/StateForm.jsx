import {createContext, useContext, useState} from "react";

const StateFormContext = createContext(null);

class FormState {
    constructor() {
        const [state, setState] = useState({count: 0, data: {}});

        this.state = state;
        this.setState = setState;
        this.tempState = state.data;
        this.isModified = false;
    }

    getValue(name, defaultValue) {
        if (this.tempState.hasOwnProperty(name)) {
            return this.tempState[name];
        }

        this.tempState[name] = defaultValue;
        return defaultValue;
    }

    setValue(name, ev) {
        if (this.tempState[name] !== ev.target.value) {
            this.isModified = true;
        }

        this.tempState[name] = ev.target.value;
        this.update();
    }

    toggleCheckedValue(name) {
        this.tempState[name] = !this.tempState[name];
        this.isModified = true;
        this.update();
    }

    update() {
        if (this.isModified) {
            console.log("Updating!")
            this.isModified = false;
            this.setState({count: this.state.count + 1, data: this.tempState});
        }

        return <></>;
    }
}

function StateForm({children, action}) {
    const state = new FormState();

    function executeAction(data) {
        action({
            data: data,
            state: state
        });
    }

    return <StateFormContext.Provider value={state}>
        <form action={executeAction}>
            {children}
            {state.update()}
        </form>
    </StateFormContext.Provider>
}

export {StateForm, StateFormContext};