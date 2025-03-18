function FormSubmitButton({classes, apiRequest, text}) {
    let allClasses = "btn btn-outline-primary";

    if (classes != null) {
        allClasses += " " + classes;
    }

    return apiRequest.isRequesting() ?
        <button type="button" className={allClasses} disabled>
            <span className="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
            <span role="status">Processing...</span>
        </button> :
        <button type="submit" className={allClasses}
                onSubmit={event => event.preventDefault()}>
            {text}
        </button>
}

export default FormSubmitButton;