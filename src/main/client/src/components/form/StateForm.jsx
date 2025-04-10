import {createContext, useContext, useState} from "react";

const StateFormContext = createContext(null);

class FormState {
    constructor() {
        const [state, setState] = useState({count: 0, data: {}, defaults: {}});

        this.state = state;
        this.setState = setState;
        this.tempState = state.data;
        this.tempDefault = state.defaults;
        this.isModified = false;
    }

    getValue(name, defaultValue) {
        if (this.tempState.hasOwnProperty(name)) {
            return this.tempState[name];
        }

        this.tempDefault[name] = defaultValue;
        this.tempState[name] = defaultValue;
        return defaultValue;
    }

    setValue(name, value) {
        if (this.tempState[name] !== value) {
            this.isModified = true;
        }

        this.setDirectValue(name, value);
    }

    setDirectValue(name, value) {
        this.tempState[name] = value;
        this.update();
    }

    toggleCheckedValue(name) {
        this.tempState[name] = !this.tempState[name];
        this.isModified = true;
        this.update();
    }

    setFullState(newState) {
        if (typeof(newState) !== "object") {
            return;
        }

        this.tempState = newState;
        this.isModified = true;
        this.update();
    }

    reset() {
        this.tempState = {};
        this.isModified = true;
        this.update();
    }

    update() {
        if (this.isModified) {
            console.log("Updating!")
            this.isModified = false;
            this.setState({count: this.state.count + 1, data: this.tempState, defaults: this.tempDefault});
        }

        return <></>;
    }
}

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

export {StateForm, StateFormContext};