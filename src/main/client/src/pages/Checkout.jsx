function checkoutRow(bag, item) {
    return (<tr>
        <th scope="row">{item.itemId}</th>
        <td>{item.itemName}</td>
        <td>{item.count}</td>
        <td>
            <button type="button" className="btn btn-sm btn-outline-danger text-danger-emphasis"
                    onClick={() => bag.removeItem(item.itemId)}>
                <i className="bi bi-trash"></i>
            </button>
        </td>
    </tr>);
}

function Checkout({bag}) {
    return (<div className="d-flex flex-column contents">
        <h1 className="fw-bold text-center">Borrow items</h1>
        <div className="d-flex justify-content-center py-4">
            <div className="col-5 mx-3 mb-3">
                <table className="table table-hover text-start table-transparent table-body">
                    <thead>
                    <tr>
                        <th scope="col">Item ID</th>
                        <th scope="col">Name</th>
                        <th scope="col">Count</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    {bag.list().map(item => checkoutRow(bag, item))}
                    </tbody>
                </table>
            </div>
            <div className="vr"></div>
            <div className="col-3 mx-3 mb-3">
                <form>
                    <h2 className="mb-5">Borrow {bag.bagCount()} item(s)</h2>
                    <div className="form-floating mb-3">
                        <input className="form-control" aria-required="true" type="date"/>
                        <label className="form-label">Borrow until</label>
                    </div>
                    <button type="button" className="btn btn-primary w-100" onClick={() => bag.updateBag([])}>
                        Borrow
                    </button>
                </form>
            </div>
        </div>
    </div>);
}

export default Checkout;