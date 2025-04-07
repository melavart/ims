/**
 * Remove all empty strings from the given list
 * @param list Input list containing empty string
 * @returns {*[]} Same list with empty strings removed
 * @constructor
 */
function RemoveEmpty(list) {
    let i = 0;
    let result = [];
    while (i < list.length) {
        if (list[i] !== "") {
            result.push(list[i]);
        }

        i++;
    }

    return result;
}

/**
 * Check if two location strings match with each other.
 * When encountering a * in the location, it will act as a wildcard.
 * @param location Location A to check, allow * during evaluation
 * @param currentPath Location B to check, does not allow * operator
 * @returns {boolean} Whether the two locations match
 * @constructor
 */
function LocationsMatch(location, currentPath) {
    if (!currentPath.startsWith("/")) { // Make sure they both either start with / or both don't start with /
        currentPath = "/" + currentPath;
    }

    const splitLocation = RemoveEmpty(location.split("/"));
    const splitPath = RemoveEmpty(currentPath.split("/"));

    if (splitLocation.length !== splitPath.length) {
        return false;
    }

    for (let i = 0; i < splitLocation.length; i++) {
        if (splitLocation[i] === "*") {
            continue;
        }

        if (splitLocation[i] !== splitPath[i]) {
            return false;
        }
    }

    return true;
}

/**
 * Check if the current path has the given element selected.
 *
 * Will go through subPages if needed.
 *
 * @param element The element to check for (from data/pages.jsx)
 * @param path The current path
 * @returns {boolean} Whether this element is selected
 * @constructor
 */
function LocationSelected(element, path) {
    if (element.url != null && LocationsMatch(element.url, path)) {
        return true;
    }

    if (element.subPages != null) {
        for (const subPage of element.subPages) {
            if (LocationSelected(subPage, path)) {
                return true;
            }
        }
    }

    for (const url of element.additional) {
        if (LocationsMatch(url, path)) {
            return true;
        }
    }
}

export default LocationSelected;