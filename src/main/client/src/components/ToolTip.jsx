import {useEffect, useRef} from "react";
import Tooltip from "bootstrap/js/src/tooltip.js";


function ToolTip({children, title, className, placement = 'right', trigger = 'hover'}) {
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

export default ToolTip;