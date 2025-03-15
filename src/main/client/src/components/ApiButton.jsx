function ApiButton({classes, apiRequest, children, requestData = null, pathExtension = null}) {
    let allClasses = "btn btn-outline-primary";

    if (classes != null) {
        allClasses += " " + classes;
    }

    return apiRequest.isRequesting() ?
        <button type="button" className={allClasses} disabled>
            <span className="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
            <span role="status">Processing...</span>
        </button> :
        <button type="button" className={allClasses}
                onClick={() => apiRequest.request(requestData, pathExtension)}>
            {children}
        </button>
}

export default ApiButton;