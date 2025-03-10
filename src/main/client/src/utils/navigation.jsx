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

function LocationsMatch(location, currentPath) {
    if (!currentPath.startsWith("/")) {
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