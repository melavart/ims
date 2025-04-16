import {useEffect, useRef} from "react";
import Tooltip from "bootstrap/js/src/tooltip.js";
import PropTypes from "prop-types";

const tooltipRegister = {}

// Convention for id: {filename}-{description}
function ToolTip({children, title, className, id, placement = "right", trigger = "hover focus"}) {
    const tooltipRef = useRef(null);

    useEffect(() => {
        if (tooltipRef == null) return;

        const previous = tooltipRegister[id];
        let visible = false;
        if (previous != null) { // Disable the previous instance after a rerender
            visible = previous._isShown();
            previous.hide();
            previous.disable();
        }

        // Register the new tooltip
        tooltipRegister[id] = new Tooltip(tooltipRef.current, {
            title: title,
            placement: placement,
            trigger: trigger
        });

        if (visible) { // Show the new one if the previous was visible
            tooltipRegister[id].show();
        }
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
    id: PropTypes.string.isRequired,
    placement: PropTypes.oneOf(["top", "right", "bottom", "left"]),
    trigger: PropTypes.oneOf(["hover", "focus", "hover focus", "manual"])
}

export default ToolTip;