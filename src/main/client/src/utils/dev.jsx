function getApiUrl(url) {
    if (import.meta.env.DEV) {
        return `http://localhost:8080${url}`;
    } else {
        return url;
    }
}

export default getApiUrl;