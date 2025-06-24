/**
 * Development helper to allow running the front-end on a different port.
 * @param url The url a request needs to be made to
 * @returns {string} The new url for the request
 */
function getApiUrl(url) {
    // if (import.meta.env.DEV) {
    //     return `http://localhost:8080${url}`;
    // } else {
    //     return url;
    // }
    return url;
}

export default getApiUrl;