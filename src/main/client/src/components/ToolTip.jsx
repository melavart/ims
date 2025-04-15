import {useEffect, useRef} from "react";
import Tooltip from "bootstrap/js/src/tooltip.js";
import PropTypes from "prop-types";


function ToolTip({children, title, className, placement = "right", trigger = "hover focus"}) {
    const tooltipRef = useRef(null);

    useEffect(() => {
        if (tooltipRef == null) return;

        new Tooltip(tooltipRef.current, {
            title: title,
            placement: placement,
            trigger: trigger
        })
    })

    return (
        <span ref={tooltipRef} className={className}>
            {children}
        </span>
    )
}

ToolTip.propTypes = {
    children: PropTypes.element.isRequired,
    title: PropTypes.string.isRequired,
    className: PropTypes.string,
    placement: PropTypes.oneOf(["top", "right", "bottom", "left"]),
    trigger: PropTypes.oneOf(["hover", "focus",  "hover focus", "manual"])
}

export default ToolTip;